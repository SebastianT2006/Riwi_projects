package com.hotelnova.service;

import com.hotelnova.dao.BookingDAO;
import com.hotelnova.dao.GuestDAO;
import com.hotelnova.dao.RoomDAO;
import com.hotelnova.exception.*;
import com.hotelnova.model.entity.Booking;
import com.hotelnova.model.entity.Guest;
import com.hotelnova.model.entity.Room;
import com.hotelnova.model.enums.BookingStatus;
import com.hotelnova.model.enums.RoomStatus;
import com.hotelnova.model.enums.RoomType;
import com.hotelnova.service.impl.BookingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock private BookingDAO bookingDAO;
    @Mock private RoomDAO    roomDAO;
    @Mock private GuestDAO   guestDAO;

    private BookingService bookingService;

    private Room  availableRoom;
    private Room  occupiedRoom;
    private Guest activeGuest;
    private Guest inactiveGuest;

    private static final LocalDate CHECK_IN  = LocalDate.now().plusDays(1);
    private static final LocalDate CHECK_OUT = LocalDate.now().plusDays(3);

    @BeforeEach
    void setUp() {
        bookingService = new BookingServiceImpl(bookingDAO, roomDAO, guestDAO);

        availableRoom = new Room(1, "101", RoomType.SINGLE, 80000, RoomStatus.AVAILABLE, "Test room");
        occupiedRoom  = new Room(2, "102", RoomType.DOUBLE, 130000, RoomStatus.OCCUPIED,  "Occupied room");
        activeGuest   = new Guest(1, "12345678", "Carlos", "López", "carlos@mail.com", "3001234567", true);
        inactiveGuest = new Guest(2, "87654321", "Ana",   "Torres", "ana@mail.com",   "3009876543", false);
    }


    @Test
    @DisplayName("Should throw DuplicateRoomNumberException when room number already exists")
    void testUniqueRoomNumber() {
        com.hotelnova.service.RoomService roomService =
                new com.hotelnova.service.impl.RoomServiceImpl(roomDAO);

        when(roomDAO.existsByRoomNumber("101")).thenReturn(true);

        Room duplicateRoom = new Room(0, "101", RoomType.SINGLE, 80000, RoomStatus.AVAILABLE, "Dup");

        assertThrows(DuplicateRoomNumberException.class,
                () -> roomService.createRoom(duplicateRoom),
                "Debería lanzar DuplicateRoomNumberException para numero duplicado");
    }


    @Test
    @DisplayName("Should throw RoomNotAvailableException when room is OCCUPIED")
    void testRoomAvailabilityCheck() {
        when(roomDAO.findById(2)).thenReturn(Optional.of(occupiedRoom));
        when(guestDAO.findById(1)).thenReturn(Optional.of(activeGuest));

        assertThrows(RoomNotAvailableException.class,
                () -> bookingService.createBooking(2, 1, 1, CHECK_IN, CHECK_OUT),
                "Debería lanzar RoomNotAvailableException para habitación ocupada");
    }

    @Test
    @DisplayName("Should throw GuestInactiveException when guest is not active")
    void testActiveGuestValidation() {
        when(guestDAO.findById(2)).thenReturn(Optional.of(inactiveGuest));

        assertThrows(GuestInactiveException.class,
                () -> bookingService.createBooking(1, 2, 1, CHECK_IN, CHECK_OUT),
                "Debería lanzar GuestInactiveException para huesped inactivo");
    }


    @Test
    @DisplayName("Should throw InvalidBookingDateException when check-in is not before check-out")
    void testDateValidation() {
        LocalDate sameDay = LocalDate.now().plusDays(2);

        assertThrows(InvalidBookingDateException.class,
                () -> bookingService.createBooking(1, 1, 1, sameDay, sameDay),
                "Debería lanzar InvalidBookingDateException cuando check-in == check-out");

        assertThrows(InvalidBookingDateException.class,
                () -> bookingService.createBooking(1, 1, 1, CHECK_OUT, CHECK_IN),
                "Debería lanzar InvalidBookingDateException cuando check-in > check-out");
    }


    @Test
    @DisplayName("Should throw OverlappingBookingException when dates overlap for same room")
    void testNoOverlappingBookings() {
        when(guestDAO.findById(1)).thenReturn(Optional.of(activeGuest));
        when(roomDAO.findById(1)).thenReturn(Optional.of(availableRoom));
        when(bookingDAO.hasOverlap(eq(1), any(), any(), eq(0))).thenReturn(true);

        assertThrows(OverlappingBookingException.class,
                () -> bookingService.createBooking(1, 1, 1, CHECK_IN, CHECK_OUT),
                "Debería lanzar OverlappingBookingException para reservas solapadas");
    }


    @Test
    @DisplayName("Should throw CheckOutWithoutCheckInException when booking is not ACTIVE")
    void testCheckOutWithoutActiveBooking() {
        Booking checkedOutBooking = new Booking(
                10, 1, 1, 1, CHECK_IN, CHECK_OUT, BookingStatus.CHECKED_OUT, 200000);
        when(bookingDAO.findById(10)).thenReturn(Optional.of(checkedOutBooking));

        assertThrows(CheckOutWithoutCheckInException.class,
                () -> bookingService.checkOut(10),
                "Debería lanzar CheckOutWithoutCheckInException para reserva ya finalizada");
    }

    @Test
    @DisplayName("Should calculate stay cost correctly: nights × pricePerNight × (1 + taxRate)")
    void testCostCalculation() {
        // 2 nights × $80,000 × 1.19 (IVA 19%) = $190,400
        double pricePerNight = 80_000.0;
        LocalDate in  = LocalDate.of(2025, 6, 1);
        LocalDate out = LocalDate.of(2025, 6, 3); // 2 nights

        double taxRate = com.hotelnova.config.AppConfig.getInstance().getTaxRate();
        double expected = 2 * pricePerNight * (1 + taxRate);
        double actual   = bookingService.calculateCost(pricePerNight, in, out);

        assertEquals(expected, actual, 0.01,
                "El costo calculado debe ser noches × precio × (1 + IVA)");
        assertTrue(actual > 2 * pricePerNight,
                "El costo con IVA debe ser mayor que el precio base");
    }



@Test
void shouldHandleZeroPriceRoom() {
    double result = bookingService.calculateCost(0, CHECK_IN, CHECK_OUT);

    assertEquals(0, result);
}

    @Test
    @DisplayName("Should create booking successfully when all validations pass")
    void testSuccessfulBookingCreation() {
        when(guestDAO.findById(1)).thenReturn(Optional.of(activeGuest));
        when(roomDAO.findById(1)).thenReturn(Optional.of(availableRoom));
        when(bookingDAO.hasOverlap(anyInt(), any(), any(), anyInt())).thenReturn(false);
        when(bookingDAO.save(any())).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(99);
            return b;
        });

        Booking booking = bookingService.createBooking(1, 1, 1, CHECK_IN, CHECK_OUT);

        assertNotNull(booking);
        assertEquals(99, booking.getId());
        assertEquals(BookingStatus.ACTIVE, booking.getStatus());
        assertTrue(booking.getTotalCost() > 0);
    }

@Test
    void shouldRejectOccupiedRoom() {
        when(roomDAO.findById(2)).thenReturn(Optional.of(occupiedRoom));
        when(guestDAO.findById(1)).thenReturn(Optional.of(activeGuest));

        assertThrows(RoomNotAvailableException.class,
                () -> bookingService.createBooking(2, 1, 1, CHECK_IN, CHECK_OUT));
    }

    @Test
    void shouldRejectInactiveGuest() {
        when(guestDAO.findById(2)).thenReturn(Optional.of(inactiveGuest));

        assertThrows(GuestInactiveException.class,
                () -> bookingService.createBooking(1, 2, 1, CHECK_IN, CHECK_OUT));
    }

    @Test
    void shouldValidateDates() {
        assertThrows(InvalidBookingDateException.class,
                () -> bookingService.createBooking(1, 1, 1, CHECK_OUT, CHECK_IN));
    }

    @Test
    void shouldPreventOverlappingBookings() {
        when(roomDAO.findById(1)).thenReturn(Optional.of(availableRoom));
        when(guestDAO.findById(1)).thenReturn(Optional.of(activeGuest));
        when(bookingDAO.hasOverlap(anyInt(), any(), any(), anyInt())).thenReturn(true);

        assertThrows(OverlappingBookingException.class,
                () -> bookingService.createBooking(1, 1, 1, CHECK_IN, CHECK_OUT));
    }

    @Test
    void shouldNotCheckoutIfAlreadyClosed() {
        Booking b = new Booking(1, 1, 1, 1, CHECK_IN, CHECK_OUT, BookingStatus.CHECKED_OUT, 100000);
        when(bookingDAO.findById(1)).thenReturn(Optional.of(b));

        assertThrows(CheckOutWithoutCheckInException.class,
                () -> bookingService.checkOut(1));
    }



    @Test
    void shouldCreateBookingSuccessfully() {
        when(roomDAO.findById(1)).thenReturn(Optional.of(availableRoom));
        when(guestDAO.findById(1)).thenReturn(Optional.of(activeGuest));
        when(bookingDAO.hasOverlap(anyInt(), any(), any(), anyInt())).thenReturn(false);

        when(bookingDAO.save(any())).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(10);
            return b;
        });

        Booking result = bookingService.createBooking(1, 1, 1, CHECK_IN, CHECK_OUT);

        assertNotNull(result);
        assertEquals(10, result.getId());
        assertEquals(BookingStatus.ACTIVE, result.getStatus());
    }

    @Test
    void shouldCheckoutSuccessfully() {
        Booking active = new Booking(1, 1, 1, 1, CHECK_IN, CHECK_OUT, BookingStatus.ACTIVE, 100000);

        when(bookingDAO.findById(1)).thenReturn(Optional.of(active));
        when(bookingDAO.checkOut(1)).thenReturn(true);

        assertTrue(bookingService.checkOut(1));
    }




@Test
void shouldFailIfGuestDoesNotExist() {

    when(guestDAO.findById(99)).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class,
            () -> bookingService.createBooking(1, 99, 1, CHECK_IN, CHECK_OUT));
}
    @Test
    void shouldAllowOneNightStay() {
        LocalDate in = LocalDate.now().plusDays(1);
        LocalDate out = in.plusDays(1);

        when(roomDAO.findById(1)).thenReturn(Optional.of(availableRoom));
        when(guestDAO.findById(1)).thenReturn(Optional.of(activeGuest));
        when(bookingDAO.hasOverlap(anyInt(), any(), any(), anyInt())).thenReturn(false);
        when(bookingDAO.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Booking booking = bookingService.createBooking(1, 1, 1, in, out);

        assertNotNull(booking);
    }

    @Test
    void shouldCalculateCostWithTax() {
        double base = 80000;
        double tax = com.hotelnova.config.AppConfig.getInstance().getTaxRate();

        double result = bookingService.calculateCost(base, CHECK_IN, CHECK_OUT);

        assertEquals(2 * base * (1 + tax), result, 0.01);
    }

    @Test
    void shouldHandleZeroPrice() {
        double result = bookingService.calculateCost(0, CHECK_IN, CHECK_OUT);
        assertEquals(0, result);
    }
}


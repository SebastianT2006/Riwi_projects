package com.startup.utils;
public class ValidarElegibilidad{
    public static boolean complejo (int puntaje,int edad,int idSede,boolean esActivo){
        boolean resultado = true;
        if((puntaje>85 && edad<30) || (idSede==1 && !esActivo)){
            resultado = true;
            
        }else{
            resultado=false;
        }
        return resultado;
    }    

}
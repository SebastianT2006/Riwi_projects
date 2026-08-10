package com.startup.utils;

public class CalculadoraSalario {
    public static double calcular(int id,double salarioBase,double bono){
        double salario = 0;
        if(id % 2 == 0){
            salario=(salarioBase+(bono * 1.20))-(salarioBase*0.05);

            

        }else{
            salario=(salarioBase+(bono * 1.10))-(salarioBase*0.05);
        }

        bono+=bono;
        System.out.println(bono);
        
        return salario;


    }
}

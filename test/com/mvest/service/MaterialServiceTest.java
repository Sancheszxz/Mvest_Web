package com.mvest.service;

import org.junit.Test;
import static org.junit.Assert.*;

public class MaterialServiceTest {

    public MaterialServiceTest() {
    }

    @Test
    public void testCalcularEstoqueFuturo_Sucesso() {
        System.out.println("Executando teste JUnit 4: calcularEstoqueFuturo");
        
        MaterialService service = new MaterialService();
        int estoqueAtual = 100;
        int retirada = 30;
        int esperado = 70;
        
        int resultado = service.calcularEstoqueFuturo(estoqueAtual, retirada);
        
        
        assertEquals(esperado, resultado);
    }

    
    @Test(expected = IllegalArgumentException.class)
    public void testCalcularEstoqueFuturo_EstoqueInsuficiente() {
        System.out.println("Executando teste JUnit 4: Exceção");
        
        MaterialService service = new MaterialService();
        
        
        service.calcularEstoqueFuturo(10, 50); 
    }
    
    @Test
    public void testPrecisaReposicao() {
        MaterialService service = new MaterialService();
        assertTrue(service.precisaReposicao(5, 10));
        assertFalse(service.precisaReposicao(20, 10));
    }
}
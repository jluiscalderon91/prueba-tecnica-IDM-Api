package com.reto.tecnico.clientes.infraestructura.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.ReactiveTransactionManager;
import org.springframework.transaction.reactive.TransactionalOperator;

/**
 * Configuracion de transacciones reactivas para R2DBC
 * TransactionalOperator permite gestionar transacciones de forma programática en entornos reactivos
 */
@Configuration
public class TransactionConfig {
    
    /**
     * Crea un bean de TransactionalOperator para gestionar transacciones reactivas
     * 
     * @param transactionManager El gestor de transacciones reactivas proporcionado por Spring
     * @return TransactionalOperator configurado
     */
    @Bean
    public TransactionalOperator transactionalOperator(ReactiveTransactionManager transactionManager) {
        return TransactionalOperator.create(transactionManager);
    }
}


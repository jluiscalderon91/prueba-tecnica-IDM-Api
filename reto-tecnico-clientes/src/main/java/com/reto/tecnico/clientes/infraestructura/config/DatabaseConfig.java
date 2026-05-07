package com.reto.tecnico.clientes.infraestructura.config;

import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import io.r2dbc.spi.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.r2dbc.convert.R2dbcCustomConversions;
import org.springframework.data.r2dbc.dialect.H2Dialect;
import org.springframework.r2dbc.connection.init.ConnectionFactoryInitializer;
import org.springframework.r2dbc.connection.init.ResourceDatabasePopulator;

import java.util.ArrayList;
import java.util.List;

/**
 * Configuracion de la base de datos H2 con R2DBC
 */
@Configuration
public class DatabaseConfig {
    
    @Bean
    public ConnectionFactoryInitializer initializer(ConnectionFactory connectionFactory) {
        ConnectionFactoryInitializer initializer = new ConnectionFactoryInitializer();
        initializer.setConnectionFactory(connectionFactory);
        
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("schema.sql"));
        
        initializer.setDatabasePopulator(populator);
        return initializer;
    }
    
    @Bean
    public R2dbcCustomConversions r2dbcCustomConversions() {
        List<Converter<?, ?>> converters = new ArrayList<>();
        converters.add(new EstadoClienteToStringConverter());
        converters.add(new StringToEstadoClienteConverter());
        return R2dbcCustomConversions.of(H2Dialect.INSTANCE, converters);
    }
    
    @WritingConverter
    static class EstadoClienteToStringConverter implements Converter<EstadoCliente, String> {
        @Override
        public String convert(EstadoCliente source) {
            return source.name();
        }
    }
    
    @ReadingConverter
    static class StringToEstadoClienteConverter implements Converter<String, EstadoCliente> {
        @Override
        public EstadoCliente convert(String source) {
            return EstadoCliente.valueOf(source);
        }
    }
}


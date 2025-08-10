package com.gradlemedium201.configuration.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.util.StatusPrinter;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;

/**
 * Logging configuration class managing log levels, appenders, and logging patterns.
 * Handles the programmatic configuration of logback logging framework, enabling
 * dynamic log level management and multiple appender configurations.
 */
@Configuration
public class LoggingConfiguration {

    /**
     * Logback logger context used to configure loggers and appenders
     */
    private final LoggerContext loggerContext;

    /**
     * Default log level for the application
     */
    @Value("${logging.level.root:INFO}")
    private String logLevel;

    /**
     * Log pattern format for output formatting
     */
    @Value("${logging.pattern.console:%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n}")
    private String logPattern;

    /**
     * Constructor that initializes the logger context
     */
    public LoggingConfiguration() {
        this.loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
    }

    /**
     * Initialize and configure the logging system
     */
    @PostConstruct
    public void init() {
        configureLoggers();
        // Print internal status information about logback configuration
        StatusPrinter.print(loggerContext);
    }

    /**
     * Configures logger levels and appenders for the application.
     * Sets up root logger and configures specific logger configurations.
     */
    public void configureLoggers() {
        // Reset previous configurations
        loggerContext.reset();

        // Configure the root logger
        Logger rootLogger = loggerContext.getLogger(Logger.ROOT_LOGGER_NAME);
        rootLogger.setLevel(Level.toLevel(logLevel));

        // Configure console appender for all environments
        configureConsoleAppender(rootLogger);
        
        // Configure specific package log levels
        setLogLevel("com.gradlemedium201", Level.INFO);
        setLogLevel("org.springframework", Level.WARN);
        setLogLevel("org.hibernate", Level.WARN);
        
        // TODO: Add more specific logger configurations based on application needs
    }

    /**
     * Configure console appender for the given logger
     * 
     * @param logger the logger to attach the console appender to
     */
    private void configureConsoleAppender(Logger logger) {
        ch.qos.logback.core.ConsoleAppender<ILoggingEvent> consoleAppender = new ch.qos.logback.core.ConsoleAppender<>();
        consoleAppender.setContext(loggerContext);
        consoleAppender.setName("CONSOLE");
        
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(loggerContext);
        encoder.setPattern(logPattern);
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.start();
        
        consoleAppender.setEncoder(encoder);
        consoleAppender.start();
        
        logger.addAppender(consoleAppender);
    }

    /**
     * Creates a file appender for logging to a specific file.
     * Includes daily rolling strategy.
     *
     * @param fileName the name of the log file
     * @return the configured FileAppender instance
     */
    public FileAppender<ILoggingEvent> createFileAppender(String fileName) {
        RollingFileAppender<ILoggingEvent> fileAppender = new RollingFileAppender<>();
        fileAppender.setContext(loggerContext);
        fileAppender.setName(fileName + "Appender");
        fileAppender.setFile("logs/" + fileName + ".log");
        
        // Configure rolling policy
        TimeBasedRollingPolicy<ILoggingEvent> rollingPolicy = new TimeBasedRollingPolicy<>();
        rollingPolicy.setContext(loggerContext);
        rollingPolicy.setParent(fileAppender);
        rollingPolicy.setFileNamePattern("logs/" + fileName + "-%d{yyyy-MM-dd}.log");
        rollingPolicy.setMaxHistory(30); // Keep logs for 30 days
        rollingPolicy.start();
        
        fileAppender.setRollingPolicy(rollingPolicy);
        
        // Configure encoder
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(loggerContext);
        encoder.setPattern(logPattern);
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.start();
        
        fileAppender.setEncoder(encoder);
        fileAppender.start();
        
        return fileAppender;
    }

    /**
     * Sets log level for a specific logger.
     *
     * @param loggerName the name of the logger to configure
     * @param level the log level to set
     */
    public void setLogLevel(String loggerName, Level level) {
        Logger logger = loggerContext.getLogger(loggerName);
        if (logger != null) {
            logger.setLevel(level);
        } else {
            // FIXME: Handle case where logger doesn't exist - possibly create it?
            throw new IllegalArgumentException("Logger not found: " + loggerName);
        }
    }
    
    /**
     * Bean for production environment that adds a file appender
     * to the root logger for production logging
     */
    @Bean
    @Profile("prod")
    public void configureProductionLogging() {
        Logger rootLogger = loggerContext.getLogger(Logger.ROOT_LOGGER_NAME);
        FileAppender<ILoggingEvent> fileAppender = createFileAppender("application");
        rootLogger.addAppender(fileAppender);
        
        // Set production specific log levels
        setLogLevel("com.gradlemedium201", Level.WARN);
    }
    
    /**
     * Bean for development environment that adds debug appenders
     * and configures more verbose logging
     */
    @Bean
    @Profile("dev")
    public void configureDevelopmentLogging() {
        // Set development specific log levels
        setLogLevel("com.gradlemedium201", Level.DEBUG);
        
        // TODO: Add more detailed debugging configurations
    }
}
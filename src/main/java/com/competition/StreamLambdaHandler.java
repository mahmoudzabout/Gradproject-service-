package com.competition;

import com.amazonaws.serverless.exceptions.ContainerInitializationException;
import com.amazonaws.serverless.proxy.model.AwsProxyRequest;
import com.amazonaws.serverless.proxy.model.AwsProxyResponse;
import com.amazonaws.serverless.proxy.spring.SpringBootLambdaContainerHandler;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestStreamHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * AWS Lambda Handler for Spring Boot Application
 * 
 * This handler enables the Spring Boot application to run on AWS Lambda
 * using the AWS Serverless Java Container library.
 * 
 * Handler: com.competition.StreamLambdaHandler::handleRequest
 * 
 * @author Competition Platform Team
 */
public class StreamLambdaHandler implements RequestStreamHandler {
    
    private static final SpringBootLambdaContainerHandler<AwsProxyRequest, AwsProxyResponse> handler;
    
    static {
        try {
            // Initialize the Spring Boot application with the AWS profile
            handler = SpringBootLambdaContainerHandler.getAwsProxyHandler(CompetitionPlatformApplication.class, "aws");
        } catch (ContainerInitializationException e) {
            // Log the exception and re-throw as runtime exception
            e.printStackTrace();
            throw new RuntimeException("Could not initialize Spring Boot application", e);
        }
    }
    
    /**
     * Handle incoming Lambda requests
     * 
     * @param inputStream The input stream containing the request
     * @param outputStream The output stream for the response
     * @param context The Lambda execution context
     * @throws IOException If there's an error processing the request/response
     */
    @Override
    public void handleRequest(InputStream inputStream, OutputStream outputStream, Context context) throws IOException {
        handler.proxyStream(inputStream, outputStream, context);
    }
}

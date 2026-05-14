package com.address.config;

import java.io.InputStream;

import com.address.Exception.CustomException;
import com.address.Model.io.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import feign.codec.ErrorDecoder;

public class CustomErrorDecoder implements ErrorDecoder {
    
    @Override
    public Exception decode(String methodKey, feign.Response response) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.findAndRegisterModules();

        try (InputStream is = response.body().asInputStream()) {
            ErrorResponse errorResponse = mapper.readValue(is, ErrorResponse.class);
            return new CustomException(errorResponse.getMessage(), errorResponse.getStatus());
        } catch (Exception e) {
            return new CustomException("INTERNAL_SERVER_ERROR");
        }
    }
}

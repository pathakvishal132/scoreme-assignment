package com.scoreme.scheduler.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scoreme.scheduler.model.InputData;
import java.io.File;
import java.io.IOException;

public class JsonParser {
    
    private final ObjectMapper mapper;

    public JsonParser() {
        this.mapper = new ObjectMapper();
    }

    public InputData parse(String filePath) throws IOException {
        return mapper.readValue(new File(filePath), InputData.class);
    }
}

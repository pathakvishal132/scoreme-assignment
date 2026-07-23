package com.scoreme.scheduler.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.scoreme.scheduler.model.AssignmentResult;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class JsonWriter {

    private final ObjectMapper mapper;

    public JsonWriter() {
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void write(String filePath, List<AssignmentResult> results) throws IOException {
        mapper.writeValue(new File(filePath), results);
    }
}

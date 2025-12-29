package org.example.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.example.model.User;

public class FileStorage {
    // Имя файла для хранения данных
    private static final String DATA_FILE = "data.json";
    // Jackson ObjectMapper для работы с JSON
    private final ObjectMapper objectMapper;

    public FileStorage() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    // Загрузка пользователей из файла
    public Map<String, User> loadUsers() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return new HashMap<>();
        try {
            return objectMapper.readValue(
                    file,
                    objectMapper
                            .getTypeFactory()
                            .constructMapType(HashMap.class, String.class, User.class));
        } catch (IOException e) {
            System.err.println("Ошибка загрузки: " + e.getMessage());
            return new HashMap<>();
        }
    }

    // Сохранение пользователей в файл
    public void saveUsers(Map<String, User> users) {
        try {
            objectMapper.writeValue(new File(DATA_FILE), new HashMap<>(users));
        } catch (IOException e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }
}

package com.example.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private LocalDateTime timestamp;
    private String path;
    private int statusCode;
    private PaginationMetadata pagination;

    public static <T> ApiResponse<T> success(T data, String message, String path) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setMessage(message);
        response.setData(data);
        response.setTimestamp(LocalDateTime.now());
        response.setPath(path);
        response.setStatusCode(200);
        return response;
    }

    public static <T> ApiResponse<T> success(Page<T> page, String message, String path) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setMessage(message);
        response.setData((T) page.getContent());
        response.setTimestamp(LocalDateTime.now());
        response.setPath(path);
        response.setStatusCode(200);

        PaginationMetadata metadata = new PaginationMetadata();
        metadata.setTotalElements(page.getTotalElements());
        metadata.setTotalPages(page.getTotalPages());
        metadata.setCurrentPage(page.getNumber());
        metadata.setPageSize(page.getSize());
        metadata.setHasNext(page.hasNext());
        metadata.setHasPrevious(page.hasPrevious());
        response.setPagination(metadata);

        return response;
    }

    public static <T> ApiResponse<T> success(T data, String message, String path, int statusCode) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setMessage(message);
        response.setData(data);
        response.setTimestamp(LocalDateTime.now());
        response.setPath(path);
        response.setStatusCode(statusCode);
        return response;
    }


    public static <T> ApiResponse<T> error(String message, String path, int statusCode) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        response.setData(null);
        response.setTimestamp(LocalDateTime.now());
        response.setPath(path);
        response.setStatusCode(statusCode);
        return response;
    }

    public static <T> ApiResponse<T> errorWithData(String message, String path, int statusCode, T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        response.setData(data);
        response.setTimestamp(LocalDateTime.now());
        response.setPath(path);
        response.setStatusCode(statusCode);
        return response;
    }

    public static <T> ApiResponse<T> notFound(String message, String path) {
        return error(message, path, 404);
    }

    public static <T> ApiResponse<T> badRequest(String message, String path) {
        return error(message, path, 400);
    }

    public static <T> ApiResponse<T> internalServerError(String message, String path) {
        return error(message, path, 500);
    }

    public static <T> ApiResponse<T> conflict(String message, String path) {
        return error(message, path, 409);
    }


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaginationMetadata {
        private long totalElements;
        private int totalPages;
        private int currentPage;
        private int pageSize;
        private boolean hasNext;
        private boolean hasPrevious;
    }
}
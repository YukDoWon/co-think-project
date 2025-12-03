package org.iclass.wos.controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data  // Getter, Setter, toString 자동 생성
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private boolean success;  // 성공 여부
    private String message;   // 메시지 (성공 메시지 or 에러 메시지)
    private T data;           // 실제 응답 데이터 (DTO, Map, String 등 다 가능)

    // ✅ 성공 응답 (데이터만)
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "요청이 성공했습니다.", data);
    }

    // ✅ 성공 응답 (메시지만)
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(true, message, null);
    }

    // ✅ 실패 응답 (메시지)
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }

    // ✅ 실패 응답 (메시지 + 데이터)
    public static <T> ApiResponse<T> error(String message, T data) {
        return new ApiResponse<>(false, message, data);
    }
}

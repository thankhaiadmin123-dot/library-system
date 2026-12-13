package vn.edu.ictu.library.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import vn.edu.ictu.library.dto.Dtos.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static ResponseEntity<ErrorResponse> body(
            HttpStatus s, String msg) {

        return ResponseEntity.status(s)
                .body(new ErrorResponse(s.value(), msg));
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> api(ApiException e) {

        return body(e.getStatus(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> invalid(
            MethodArgumentNotValidException e) {

        String msg = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(f -> label(f.getField()) + " "
                        + viet(f.getCode(), f.getDefaultMessage()))
                .findFirst()
                .orElse("Dữ liệu không hợp lệ");

        return body(HttpStatus.BAD_REQUEST, msg);
    }

    private static String label(String field) {

        return switch (field) {

            case "isbn" -> "ISBN";
            case "title" -> "Tên sách";
            case "author" -> "Tác giả";
            case "category" -> "Thể loại";
            case "totalCopies" -> "Số bản";
            case "description" -> "Cốt truyện";
            case "username" -> "Tên đăng nhập";
            case "password" -> "Mật khẩu";
            case "fullName" -> "Họ và tên";
            case "email" -> "Email";
            case "bookId" -> "Mã sách";
            case "role" -> "Quyền";
            case "active" -> "Trạng thái";
            default -> field;
        };
    }

    private static String viet(String code, String fallback) {

        return switch (code == null ? "" : code) {

            case "NotBlank", "NotNull" ->
                    "không được để trống";

            case "Size" ->
                    "có độ dài không hợp lệ";

            case "Min" ->
                    "nhỏ hơn mức cho phép";

            case "Max" ->
                    "lớn hơn mức cho phép";

            case "Email" ->
                    "không đúng định dạng";

            case "Pattern" ->
                    "chứa ký tự không hợp lệ";

            default -> fallback;
        };
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestPartException.class
    })
    public ResponseEntity<ErrorResponse> unreadable(Exception e) {

        return body(
                HttpStatus.BAD_REQUEST,
                "Dữ liệu yêu cầu không hợp lệ"
        );
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> tooLarge(
            MaxUploadSizeExceededException e) {

        return body(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "Ảnh quá lớn, tối đa 2 MB"
        );
    }

    // Khắc phục lỗi HTTP 500 khi multipart không hợp lệ.
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ErrorResponse> malformedMultipart(
            MultipartException e) {

        return body(
                HttpStatus.BAD_REQUEST,
                "Yêu cầu tải tệp không hợp lệ"
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> integrity(
            DataIntegrityViolationException e) {

        log.warn(
                "Vi phạm ràng buộc CSDL: {}",
                e.getMostSpecificCause().getMessage()
        );

        return body(
                HttpStatus.CONFLICT,
                "Dữ liệu bị trùng hoặc vi phạm ràng buộc"
        );
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(
            NoResourceFoundException e) {

        return body(
                HttpStatus.NOT_FOUND,
                "Không tìm thấy tài nguyên"
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> method(
            HttpRequestMethodNotSupportedException e) {

        return body(
                HttpStatus.METHOD_NOT_ALLOWED,
                "Phương thức không được hỗ trợ"
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> other(Exception e) {

        log.error("Unhandled error", e);

        return body(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Lỗi hệ thống"
        );
    }
}
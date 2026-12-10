package id.ac.polinema.lumajang.lumajang_resilient.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.validation.ConstraintViolationException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Menangani validasi DTO request
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(
                        error.getField(),
                        error.getDefaultMessage() != null
                                ? error.getDefaultMessage()
                                : "Data tidak valid"
                )
        );

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Data yang dikirim tidak memenuhi validasi."
        );

        problem.setTitle("Validasi gagal");
        problem.setProperty("errors", errors);

        return ResponseEntity.badRequest().body(problem);
    }

    // Menangani kesalahan validasi parameter
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> handleConstraintViolation(
            ConstraintViolationException ex) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Parameter yang dikirim tidak valid."
        );

        problem.setTitle("Parameter tidak valid");
        problem.setProperty(
                "errors",
                ex.getConstraintViolations().stream()
                        .map(error ->
                                error.getPropertyPath() + ": " + error.getMessage()
                        )
                        .toList()
        );

        return ResponseEntity.badRequest().body(problem);
    }

    // Menangani ResponseStatusException, misalnya 400 dan 404
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> handleResponseStatus(
            ResponseStatusException ex) {

        HttpStatusCode status = ex.getStatusCode();

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                status,
                ex.getReason() != null
                        ? ex.getReason()
                        : "Permintaan tidak dapat diproses."
        );

        problem.setTitle("Permintaan gagal");

        return ResponseEntity.status(status).body(problem);
    }

    // Menangani JSON yang tidak valid
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleInvalidJson(
            HttpMessageNotReadableException ex) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Format JSON tidak valid atau tipe data tidak sesuai."
        );

        problem.setTitle("Format data tidak valid");

        return ResponseEntity.badRequest().body(problem);
    }

    // Menangani pelanggaran constraint database
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDatabaseError(
            DataIntegrityViolationException ex) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "Data tidak dapat disimpan karena melanggar aturan database."
        );

        problem.setTitle("Konflik data");

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }

    // Menangani file upload yang melebihi batas ukuran
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ProblemDetail> handleMaxUploadSize(
            MaxUploadSizeExceededException ex) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "Ukuran file yang diunggah melebihi batas maksimal."
        );

        problem.setTitle("Ukuran file terlalu besar");

        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(problem);
    }

    // Login dengan email/kata sandi salah harus menghasilkan HTTP 401.
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleBadCredentials(
            BadCredentialsException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Email atau kata sandi salah."
        );
        problem.setTitle("Autentikasi gagal");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problem);
    }

    // Akun yang dinonaktifkan tidak boleh login.
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ProblemDetail> handleDisabled(
            DisabledException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN,
                "Akun pengguna tidak aktif."
        );
        problem.setTitle("Akun tidak aktif");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problem);
    }

    // Permintaan dari role yang tidak berhak menghasilkan HTTP 403.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(
            AccessDeniedException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN,
                "Kamu tidak memiliki izin untuk melakukan tindakan ini."
        );
        problem.setTitle("Akses ditolak");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problem);
    }

    // Kesalahan aturan bisnis yang dilempar sebagai IllegalArgumentException.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleIllegalArgument(
            IllegalArgumentException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage() != null ? ex.getMessage() : "Permintaan tidak valid."
        );
        problem.setTitle("Permintaan tidak valid");
        return ResponseEntity.badRequest().body(problem);
    }

    // Menangani error server yang tidak terduga
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGeneralError(
            Exception ex) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Terjadi kesalahan pada server. Silakan coba kembali."
        );

        problem.setTitle("Internal server error");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(problem);
    }
}
package moe.bemly.agriculture.message.center.result;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;

@Data
public class Result<T> implements Serializable {

    private boolean ok = false;

    private int code = Code.OK.getCode();

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String message;

    public Result(boolean ok, int code, String message, T data) {
        this.ok = ok;
        this.code = code;
        this.message = message;
        this.data = data;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private T data;

    public static <T> Result<T> ok() {
        return ok("OK");
    }

    public static <T> Result<T> ok(String message) {
        return ok(Code.OK, message);
    }

    public static <T> Result<T> ok(Code code, String message) {
        return ok(code, message, null);
    }

    public static <T> Result<T> ok(Code code, String message, T data) {
        return new Result<T>(true, code.getCode(), message, data);
    }

    public static <T> Result<T> ok(T data) {
        return ok(data,"OK");
    }

    public static <T> Result<T> ok(T data, String message) {
        return ok(Code.OK, message, data);
    }

    public static <T> Result<T> fail() {
        return new Result<>(false, Code.FAILURE.getCode(), "error", null);
    }

    public static <T> Result<T> fail(String message) {
        return fail(Code.FAILURE, message);
    }

    public static <T> Result<T> fail(Code code, String message) {
        return fail(code, message, null);
    }

    public static <T> Result<T> fail(Code code, String message, T data) {
        return new Result<>(false, code.getCode(), message, data);
    }

    public static <T> Result<T> fail(T data) {
        return fail(Code.FAILURE, "error", data);
    }

    public static <T> Result<T> fail(T data, String message) {
        return fail(Code.FAILURE, message, data);
    }

    public enum Code {
        OK(200), FAILURE(500), NotFound(3404), NO_AUTH(4001), LOGIN_TIMEOUT(4002), INVALID_TOKEN(4003);

        private int code;

        Code(int code) {
            this.code = code;
        }

        public int getCode() {
            return code;
        }

        public void setCode(int code) {
            this.code = code;
        }
    }
}

package com.shortreel.dto;
import java.util.List;

public class BaseEntryDto {
    public String code;
    public String message;
    public Object data;

    public static BaseEntryDto ok() {
        BaseEntryDto d = new BaseEntryDto();
        d.code = "0";
        d.message = "ok";
        return d;
    }
}

package com.stackup.stackup.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Properties;

// 이거는 resp_code_properties 이거 쓸라고 넣어놓은거임
public class RespCodeUtil {
    private static final Properties props = new Properties();

    static {
        try (InputStream input = RespCodeUtil.class.getClassLoader().getResourceAsStream("resp_code_properties");
             InputStreamReader reader = new InputStreamReader(input, "UTF-8")) {
            props.load(reader);
        } catch (IOException e) {
            throw new RuntimeException("에러코드 로딩 실패", e);
        }
    }

    public static String getMessage(String code) {
        return props.getProperty(code, "정의되지 않은 에러");
    }


}

package moe.bemly.agriculture.security.utils;

import com.alibaba.fastjson.JSON;
import moe.bemly.agriculture.result.R;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

public class HttpResponseUtils {

    public static void sendResponse(HttpServletResponse resp, R r){
      resp.setContentType("text/html;charset=utf-8");
        PrintWriter writer = null;
        try {
            writer = resp.getWriter();
            writer.write(JSON.toJSONString(r));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }finally {
            writer.flush();
            writer.close();
        }
    }

}

package moe.bemly.agriculture.result;

import moe.bemly.agriculture.enum1.ResponseCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

@Data
public class R {

    private Integer code;

    private String message;

    private HashMap<String, Object> dataMap = new HashMap<String, Object>();

    private R() {
    }

    public static R ok() {
        R r = new R();
        r.setCode(ResponseCode.SUCCESS.getCode());
        r.setMessage(ResponseCode.SUCCESS.getMessage());
        return r;
    }

    public static R error(){
        R r = new R();
        r.setCode(ResponseCode.FAIL.getCode());
        r.setMessage(ResponseCode.FAIL.getMessage());
        return r;
    }

    public static R error(ResponseCode responseCode){
        R r = new R();
        r.setCode(responseCode.getCode());
        r.setMessage(responseCode.getMessage());
        return r;
    }

    public static R error(Integer code,String message){
        R r = new R();
        r.setCode(code);
        r.setMessage(message);
        return r;
    }

    public R data(String key,Object val){
       this.dataMap.put(key,val);
       return this;
    }

    public R data(Map<String,Object> maps){
        Set<Map.Entry<String, Object>> entries = maps.entrySet();
        Iterator<Map.Entry<String, Object>> it = entries.iterator();
        while (it.hasNext()){
            Map.Entry<String, Object> next = it.next();
            String key = next.getKey();
            Object value = next.getValue();
            this.dataMap.put(key,value);
        }
        return this;
    }

}

package com.zjkj.booster.util;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 判断是否为空的工具类
 */
public class EmptyUtil {
	
	/**
	 * 普通对象为空
	 * @param obj 对象
	 * @return boolean
	 */
	public static boolean isEmpty(Object obj) {
	    if (obj == null){
	        return true;
        }
	    if (obj instanceof CharSequence){
	       return ((CharSequence) obj).length() == 0;
        }
        if (obj instanceof List){
            return isEmpty((List) obj);
        }
        if (obj instanceof Map){
            return isEmpty((Map) obj);
        }
        if (obj instanceof Object[]){
            return isEmpty((Object[]) obj);
        }
        if (obj instanceof Collection){
            return isEmpty((Collection) obj);
        }
        return "".equals(obj);
	}
    /**
     * 普通对象不为空
     * @param obj 对象
     * @return boolean
     */
    public static boolean isNotEmpty(Object obj) {
        return !isEmpty(obj);
    }

    /**
     * 判断多个对象是否为空，有一个为空都返回true
     * @param objs 对象列表
     * @return boolean
     */
    public static boolean isEmpties(Object... objs) {
        if (objs == null || objs.length == 0){
            return true;
        }
        for (Object o : objs) {
            boolean empty = isEmpty(o);
            if (empty){
                return true;
            }
        }
        return false;
    }
    /**
     * 判断多个对象是否不为空，所有不为空才返回true
     * @param objs 对象列表
     * @return boolean
     */
    public static boolean isNotEmpties(Object... objs) {
        if (objs == null || objs.length == 0){
            return false;
        }
        for (Object o : objs) {
            boolean empty = isEmpty(o);
            if (empty){
                return false;
            }
        }
        return true;
    }

    /**
     * 判断字符是否为空
     * @param str 字符串
     * @return boolean
     */
    public static boolean isEmpty(String str) {
        return str == null || str.length()==0;
    }
    /**
     * 判断集合是否为空
     * @param collection 集合
     * @return boolean
     */
    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }
    /**
     * 判断Map是否为空
     * @param map map
     * @return boolean
     */
    public static boolean isEmpty(Map<?, ?> map) {
        return map == null || map.isEmpty();
    }

    /**
     * 判断数组是否为空
     * @param array 数组
     * @return boolean
     */
    public static boolean isEmpty(Object[] array) {
        return array == null || array.length == 0;
    }

    /**
     * 判断List是否为空
     * @param list 列表
     * @return boolean
     */
    public static boolean isEmpty(List<?> list) {
        return list == null || list.size() == 0;
    }

	/**
     * 判断对象或对象数组中每一个对象是否为空: 对象为null，字符序列长度为0，集合类、Map为empty 
     * @param obj 对象
     * @return boolean
     */  
    public static boolean isNullOrEmpty(Object obj) {
        if (obj == null)  
            return true;  
  
        if (obj instanceof CharSequence)
            return ((CharSequence) obj).length() == 0;
  
        if (obj instanceof Collection)
            return ((Collection) obj).isEmpty();
  
        if (obj instanceof Map)
            return ((Map) obj).isEmpty();
  
        if (obj instanceof Object[]) {
            Object[] object = (Object[]) obj;
            if (object.length == 0) {  
                return true;  
            }  
            boolean empty = true;  
            for (int i = 0; i < object.length; i++) {  
                if (!isNullOrEmpty(object[i])) {  
                    empty = false;  
                    break;  
                }  
            }  
            return empty;  
        }  
        return false;  
    }  

}

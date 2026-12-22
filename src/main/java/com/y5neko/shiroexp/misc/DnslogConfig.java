package com.y5neko.shiroexp.misc;

import com.alibaba.fastjson.JSONObject;
import com.y5neko.shiroexp.request.HttpRequest;
import okhttp3.FormBody;

import java.util.HashMap;
import java.util.Map;

public class DnslogConfig {
    public static String[] getDnslogDomain(){
        Map<String, String> headers = new HashMap<>();

        com.y5neko.shiroexp.object.ResponseOBJ responseOBJ = HttpRequest.httpRequest_simple(
                "https://dnslog.org/new_gen",
                new FormBody.Builder().add("domain", "log.dnslog.sbs.").build(),
                headers, "POST");
        if (responseOBJ == null || responseOBJ.getResponse() == null) {
            throw new IllegalStateException("获取 DNSLog 域名失败：请求无响应");
        }
        String response = Tools.bytesToString(responseOBJ.getResponse());
        JSONObject jsonObject = JSONObject.parseObject(response);
        if (jsonObject == null) {
            throw new IllegalStateException("获取 DNSLog 域名失败：响应解析失败");
        }
        String domain = jsonObject.getString("domain");
        String key = jsonObject.getString("key");
        String token = jsonObject.getString("token");
        if (domain == null || token == null) {
            throw new IllegalStateException("获取 DNSLog 域名失败：响应缺少 domain/token 字段");
        }
        return new String[]{domain, key, token};
    }

    public static String getDnslogRecord(String[] dnslogInfo){
        Map<String, String> headers = new HashMap<>();

        if (dnslogInfo == null || dnslogInfo.length < 3 || dnslogInfo[2] == null) {
            throw new IllegalArgumentException("DNSLog 信息不完整");
        }
        com.y5neko.shiroexp.object.ResponseOBJ responseOBJ = HttpRequest.httpRequest_simple(
                "https://dnslog.org/" + dnslogInfo[2],
                new FormBody.Builder().add("domain", "log.dnslog.sbs.").build(),
                headers, "POST");
        if (responseOBJ == null || responseOBJ.getResponse() == null) {
            throw new IllegalStateException("查询 DNSLog 记录失败：请求无响应");
        }
        return Tools.bytesToString(responseOBJ.getResponse());
    }

    public static void main(String[] args) {
        System.out.println(getDnslogRecord(new String[]{"e2d71c72.dns.su18.org.", "e2d71c72", "nnahtjzrbgxc"}));
    }
}

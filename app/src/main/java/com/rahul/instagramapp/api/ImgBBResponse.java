package com.rahul.instagramapp.api;




public class ImgBBResponse {
    public Data data;
    public boolean success;

    public Data getData(){
        return data;
    }
    public class Data {
        public String url;
        public String getUrl(){
            return url;
        }
    }
}
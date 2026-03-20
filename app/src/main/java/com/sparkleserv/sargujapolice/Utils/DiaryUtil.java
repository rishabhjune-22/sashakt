package com.sparkleserv.sargujapolice.Utils;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;

public class DiaryUtil {

    public static String loadJSONFromAsset(Context context, String fileName) {
        String json = null;
        try {
            InputStream is = context.getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }
    public static String loadJSONFromDirectory(Context context,String fileName) throws JSONException {
        String responce=null;
        try {
            File file = new File(context.getExternalFilesDir(null), fileName);
            FileReader fileReader = new FileReader(file);
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            StringBuilder stringBuilder = new StringBuilder();
            String line = bufferedReader.readLine();
            while (line != null) {
                stringBuilder.append(line).append("\n");
                line = bufferedReader.readLine();
            }
            bufferedReader.close();
            responce = stringBuilder.toString();
        }catch (IOException ex){
            ex.printStackTrace();
            return null;
        }
        JSONObject jsonObj = new JSONObject(responce);
        JSONArray data  = jsonObj.getJSONArray("data");
        return data+"";
    }
}

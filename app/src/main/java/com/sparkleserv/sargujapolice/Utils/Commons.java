package com.sparkleserv.sargujapolice.Utils;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.util.Base64;

import com.sparkleserv.sargujapolice.Listners.NinjaButtonListener;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class Commons {
    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }
    public static void showAlert(Context context,int typeofmsg, String msg) {
        final NinjaDialogAlert ninjaDialogAlert = new NinjaDialogAlert(context);
        if(typeofmsg==0) {
            ninjaDialogAlert.init(" OK ", "Message", msg);
        }else if(typeofmsg==1){
            ninjaDialogAlert.init(" OK ", "Error", msg);
        }
        ninjaDialogAlert.setCancelable(false);
        ninjaDialogAlert.show();
        ninjaDialogAlert.setButtonListener(new NinjaButtonListener() {
            @Override
            public void ok() {
                ninjaDialogAlert.dismiss();
            }
        });
    }
    public static String getFileName(Context context, Uri uri) {
        Cursor mCursor = context.getApplicationContext().getContentResolver().query(uri, null, null, null, null);
        int indexedname = mCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
        int indexedsize = mCursor.getColumnIndex(OpenableColumns.SIZE);
        mCursor.moveToFirst();
        String filename = mCursor.getString(indexedname);
        Long filesize = mCursor.getLong(indexedsize);
        mCursor.close();
        return filename + " (" +filesize/1024+" KB)";
    }
    public static Long getFileSize(Context context, Uri uri) {
        Cursor mCursor = context.getApplicationContext().getContentResolver().query(uri, null, null, null, null);
        int indexedname = mCursor.getColumnIndex(OpenableColumns.SIZE);
        mCursor.moveToFirst();
        Long filesize = mCursor.getLong(indexedname);
        mCursor.close();
        return filesize/1024;
    }
    public static String dateFormat(String dateStr) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        SimpleDateFormat output = new SimpleDateFormat("dd-MM-yyyy");
        Date d = null;
        try {
            d = sdf.parse(dateStr);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        String formattedTime = output.format(d);
        return formattedTime;
    }//end
    public static String genHash(String str){
        MessageDigest instance = null;
        StringBuilder sb = new StringBuilder();
        try {
            instance = MessageDigest.getInstance("SHA-512");
            String salt="this is my secret key";
            instance.update(salt.getBytes(StandardCharsets.UTF_8));
            byte[] digest = instance.digest(str.getBytes(StandardCharsets.UTF_8));
            for (byte b : digest) {
                sb.append(Integer.toString((b & 255) + 256, 16).substring(1));
            }
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return sb.toString();
    }
    public static String sanitizeInput(String input) {
        if (input == null) return "";
        // Remove script tags, HTML tags, and trim extra spaces
        input = input.replaceAll("(?i)<script.*?>.*?</script>", ""); // remove <script> blocks
        input = input.replaceAll("<.*?>", ""); // remove all HTML tags
        input = input.replaceAll("[^\\p{L}\\p{N} .,\\-']", ""); // allow letters, numbers, space, dot, comma, dash, apostrophe
        return input.trim();
    }
    public static String maskMobileNumber(String mobile) {
        if (mobile == null) return "";
        mobile = mobile.trim();

        // Example: 9892456700 → 9892xxxx00
        if (mobile.length() >= 8) {
            String prefix = mobile.substring(0, 4);
            String suffix = mobile.substring(mobile.length() - 2);
            return prefix + "xxxx" + suffix;
        } else if (mobile.length() > 2) {
            // fallback for short test numbers
            return mobile.substring(0, 2) + "xxxx";
        } else {
            return mobile;
        }
    }

    public static boolean isStrongPassword(String password) {
        // Minimum 4 characters, any character allowed
        String passwordPattern = "^.{4,}$";
        return password != null && password.matches(passwordPattern);
    }



    public static void callNumber(Context context, String phone){
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:"+phone));
        context.startActivity(intent);
    }
    public static String decryptField(String encryptedBase64) {
        try {
            String key = "CGPSASHAKT@2231!"; // same as server
            byte[] encryptedData = Base64.decode(encryptedBase64, Base64.DEFAULT);
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes("UTF-8"), "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decrypted = cipher.doFinal(encryptedData);
            return new String(decrypted, "UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

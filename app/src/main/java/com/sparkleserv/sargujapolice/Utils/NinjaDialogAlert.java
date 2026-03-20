package com.sparkleserv.sargujapolice.Utils;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.sparkleserv.sargujapolice.Listners.NinjaButtonListener;
import com.sparkleserv.sargujapolice.R;

public class NinjaDialogAlert {

    private Context mContext;
    private Dialog mDialog;
    private NinjaButtonListener mListener;

    public NinjaDialogAlert(Context mContext) {
        this.mContext = mContext;
    }//end

    public void init(String bName, String title, String message) {
        mDialog = new Dialog(mContext);
        mDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        mDialog.setContentView(R.layout.layout_alert_single_b);
        mDialog.setTitle("Alert");
        TextView titleTV = (TextView) mDialog.findViewById(R.id.tv_title);
        TextView messageTV = (TextView) mDialog.findViewById(R.id.tv_message);

        titleTV.setText(title);
        messageTV.setText(message);

        Button dialogBOk = (Button) mDialog.findViewById(R.id.b_ok);
        dialogBOk.setText(bName);
        // if button is clicked, close the custom dialog
        dialogBOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mListener.ok();
            }
        });
    }//end

    public void show() {
        mDialog.show();
    }//end

    public void setCancelable(boolean isCancelable) {
        mDialog.setCancelable(isCancelable);
    }//end

    public void dismiss() {
        mDialog.dismiss();
    }//end

    public void setButtonListener(NinjaButtonListener mListener) {
        this.mListener = mListener;
    }//end
}

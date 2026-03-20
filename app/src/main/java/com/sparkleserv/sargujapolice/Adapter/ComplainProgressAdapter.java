package com.sparkleserv.sargujapolice.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.sparkleserv.sargujapolice.Listners.CardActionListener;
import com.sparkleserv.sargujapolice.Models.ComplainProgress;
import com.sparkleserv.sargujapolice.R;

import java.util.List;


public class ComplainProgressAdapter extends RecyclerView.Adapter<ComplainProgressAdapter.EntryInfoVH> {
    private Context mContext;
    private List<ComplainProgress> mEntryList;
//    private CardView mCardView;
    private CardActionListener mListener;
    public ComplainProgressAdapter(Context mContext, List<ComplainProgress> mEntryList) {
        this.mContext = mContext;
        this.mEntryList = mEntryList;
    }

    public void updateResult(List<ComplainProgress> mEntryList) {
        this.mEntryList = mEntryList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EntryInfoVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_progress, parent, false);
        return new EntryInfoVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryInfoVH infoVH, int position) {
        ComplainProgress Complain = mEntryList.get(position);
        if (Complain != null){
            infoVH.mTitle.setText(Complain.getProgress_status());
            infoVH.mDesc.setText( Complain.getProgress_remark());
            infoVH.mDate.setText(Complain.getProgress_date());
        }
    }

    @Override
    public int getItemCount() {
        if(mEntryList!=null && !mEntryList.isEmpty()  && mEntryList.size()>0) {
            return mEntryList.size();
        }else{
            return 0;
        }
    }

    public class EntryInfoVH extends RecyclerView.ViewHolder {
        TextView mTitle,mDesc,mDate;
        CardView mCardView;
        public EntryInfoVH(@NonNull View itemView) {
            super(itemView);
            mCardView = itemView.findViewById(R.id.card_id);
            mTitle = itemView.findViewById(R.id.tvTitle);
            mDesc = itemView.findViewById(R.id.tvDesc);
            mDate = itemView.findViewById(R.id.tvDate);
            itemView.setOnClickListener(v -> {
                mListener.onClick(getAdapterPosition());
            });
            mCardView.setOnClickListener(v -> {
                mListener.onClick(getAdapterPosition());
            });
        }
    }//end
    public void setOnCardListener(CardActionListener mListener) {
        this.mListener = mListener;
    }
//    public void setBackGround(){
//        mCardView.setCardBackgroundColor(ContextCompat.getColor(mContext,R.color.purple_200));
//    }

}

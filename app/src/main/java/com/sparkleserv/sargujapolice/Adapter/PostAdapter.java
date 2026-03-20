package com.sparkleserv.sargujapolice.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.sparkleserv.sargujapolice.Listners.CardActionListener;
import com.sparkleserv.sargujapolice.Models.News;
import com.sparkleserv.sargujapolice.Models.Postings;
import com.sparkleserv.sargujapolice.R;

import java.util.List;


public class PostAdapter extends RecyclerView.Adapter<PostAdapter.EntryInfoVH> {
    private Context mContext;
    private List<Postings> mEntryList;
    private CardActionListener mListener;
    public PostAdapter(Context mContext, List<Postings> mEntryList) {
        this.mContext = mContext;
        this.mEntryList = mEntryList;
    }

    public void updateResult(List<Postings> mEntryList) {
        this.mEntryList = mEntryList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EntryInfoVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_post, parent, false);
        return new EntryInfoVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryInfoVH infoVH, int position) {
        Postings EntryInfo = mEntryList.get(position);
        if (EntryInfo != null){
            infoVH.mTitle.setText(""+EntryInfo.getPost_name());
            infoVH.mDesc.setText(""+(!EntryInfo.getJoining_date().equals("")?"From : "+EntryInfo.getJoining_date():"")+(!EntryInfo.getRelieving_date().equals("")?"From : "+EntryInfo.getRelieving_date():""));
            infoVH.mDate.setText("District :"+EntryInfo.getDist_name()+", Thana :"+EntryInfo.getThana_name());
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
        ImageView btnDelete;
        public EntryInfoVH(@NonNull View itemView) {
            super(itemView);
            mCardView = itemView.findViewById(R.id.card_id);
            mTitle = itemView.findViewById(R.id.tvTitle);
            mDesc = itemView.findViewById(R.id.tvDesc);
            mDate = itemView.findViewById(R.id.tvDate);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            itemView.setOnClickListener(v -> {
                mListener.onClick(getAdapterPosition());
            });
            mCardView.setOnClickListener(v -> {
                mListener.onClick(getAdapterPosition());
            });
            btnDelete.setOnClickListener(v->{
                mListener.onDelete(getAdapterPosition());
            });
        }
    }//end
    public void setOnCardListener(CardActionListener mListener) {
        this.mListener = mListener;
    }

}

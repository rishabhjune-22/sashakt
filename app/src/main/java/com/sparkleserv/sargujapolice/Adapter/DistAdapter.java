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
import com.sparkleserv.sargujapolice.Models.mDistricts;
import com.sparkleserv.sargujapolice.R;

import java.util.List;


public class DistAdapter extends RecyclerView.Adapter<DistAdapter.EntryInfoVH> {
    private Context mContext;
    private List<mDistricts> mEntryList;
//    private CardView mCardView;
    private CardActionListener mListener;
    public DistAdapter(Context mContext, List<mDistricts> mEntryList) {
        this.mContext = mContext;
        this.mEntryList = mEntryList;
    }

    public void updateResult(List<mDistricts> mEntryList) {
        this.mEntryList = mEntryList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EntryInfoVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_dist, parent, false);
        return new EntryInfoVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryInfoVH infoVH, int position) {
        mDistricts Complain = mEntryList.get(position);
        if (Complain != null){
            infoVH.mTitle.setText(Complain.getDist_name_hi());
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
        TextView mTitle;
        CardView mCardView;
        public EntryInfoVH(@NonNull View itemView) {
            super(itemView);
            mCardView = itemView.findViewById(R.id.card_id);
            mTitle = itemView.findViewById(R.id.tvTitle);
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


}

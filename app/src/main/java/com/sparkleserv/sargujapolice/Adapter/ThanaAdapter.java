package com.sparkleserv.sargujapolice.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.sparkleserv.sargujapolice.Listners.CardActionListener;
import com.sparkleserv.sargujapolice.Models.OffDirectory;
import com.sparkleserv.sargujapolice.Models.mDistricts;
import com.sparkleserv.sargujapolice.Models.mThana;
import com.sparkleserv.sargujapolice.R;

import java.util.ArrayList;
import java.util.List;


public class ThanaAdapter extends RecyclerView.Adapter<ThanaAdapter.EntryInfoVH> implements Filterable {
    private Context mContext;
    private List<mThana> mEntryList;
    private List<mThana> mOriginalValues;
    private CardActionListener mListener;
    public ThanaAdapter(Context mContext, List<mThana> mEntryList) {
        this.mContext = mContext;
        this.mEntryList = mEntryList;
    }

    public void updateResult(List<mThana> mEntryList) {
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
        mThana Complain = mEntryList.get(position);
        if (Complain != null){
            infoVH.mTitle.setText(Complain.getThana_name_hi());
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

    @Override
    public Filter getFilter() {
        Filter filter = new Filter() {
            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                mEntryList = (List<mThana>) results.values;
                notifyDataSetChanged();
            }

            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();
                List<mThana> FilteredArrList = new ArrayList<mThana>();
                if (mOriginalValues == null) {
                    mOriginalValues = new ArrayList<mThana>(mEntryList);
                }
                if (constraint == null || constraint.length() == 0) {
                    results.count = mOriginalValues.size();
                    results.values = mOriginalValues;
                } else {
                    constraint = constraint.toString().toLowerCase();
                    for (int i = 0; i < mOriginalValues.size(); i++) {
                        String data = mOriginalValues.get(i).getThana_name_hi();
                        if (data.toLowerCase().contains(constraint.toString())) {
                            FilteredArrList.add(mOriginalValues.get(i));
                        }
                    }
                    results.count = FilteredArrList.size();
                    results.values = FilteredArrList;
                }
                return results;
            }
        };
        return filter;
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

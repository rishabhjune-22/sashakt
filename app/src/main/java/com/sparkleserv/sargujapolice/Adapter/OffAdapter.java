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
import com.sparkleserv.sargujapolice.Models.UserDirectory;
import com.sparkleserv.sargujapolice.R;
import com.sparkleserv.sargujapolice.Utils.Commons;

import java.util.ArrayList;
import java.util.List;


public class OffAdapter extends RecyclerView.Adapter<OffAdapter.EntryInfoVH> implements Filterable {
    private Context mContext;
    private List<OffDirectory> mEntryList;
    private List<OffDirectory> mOriginalValues;
    private CardActionListener mListener;
    public OffAdapter(Context mContext, List<OffDirectory> mEntryList) {
        this.mContext = mContext;
        this.mEntryList = mEntryList;
    }

    public void updateResult(List<OffDirectory> mEntryList) {
        this.mEntryList = mEntryList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EntryInfoVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_users, parent, false);
        return new EntryInfoVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryInfoVH infoVH, int position) {
        OffDirectory Complain = mEntryList.get(position);
        if (Complain != null){
            infoVH.mName.setText(Complain.getOff_name());
            infoVH.mPost.setText(Complain.getOff_post());
            infoVH.mTelM.setText((Complain.getOff_mobile()!=""?" Mobile :"+Complain.getOff_mobile():""));
            infoVH.mTelO.setText((Complain.getOff_cug()!=""?" CUG :"+Complain.getOff_cug():""));
            infoVH.mTelR.setText((Complain.getOff_email()!=""?" Email :"+Complain.getOff_email():""));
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
                mEntryList = (List<OffDirectory>) results.values;
                notifyDataSetChanged();
            }

            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();
                List<OffDirectory> FilteredArrList = new ArrayList<OffDirectory>();
                if (mOriginalValues == null) {
                    mOriginalValues = new ArrayList<OffDirectory>(mEntryList);
                }
                if (constraint == null || constraint.length() == 0) {
                    results.count = mOriginalValues.size();
                    results.values = mOriginalValues;
                } else {
                    constraint = constraint.toString().toLowerCase();
                    for (int i = 0; i < mOriginalValues.size(); i++) {
                        String data = mOriginalValues.get(i).getOff_name();
                        String data1 = mOriginalValues.get(i).getOff_mobile();
                        String data2 = mOriginalValues.get(i).getOff_cug();
                        if (data.toLowerCase().contains(constraint.toString()) || data1.toLowerCase().contains(constraint.toString()) ||data2.toLowerCase().contains(constraint.toString())) {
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
        TextView mName,mPost,mTelO,mTelR,mTelM;
        CardView mCardView;
        public EntryInfoVH(@NonNull View itemView) {
            super(itemView);
            mCardView = itemView.findViewById(R.id.card_id);
            mName = itemView.findViewById(R.id.tvName);
            mPost = itemView.findViewById(R.id.tvPost);
            mTelO = itemView.findViewById(R.id.tvTelO);
            mTelR = itemView.findViewById(R.id.tvTelR);
            mTelM = itemView.findViewById(R.id.tvthana);
            mTelM.setOnClickListener(v->{
                Commons.callNumber(mContext,mTelM.getText().toString());
            });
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

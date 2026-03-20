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
import com.sparkleserv.sargujapolice.Models.mThana;
import com.sparkleserv.sargujapolice.R;
import com.sparkleserv.sargujapolice.Utils.Commons;

import java.util.ArrayList;
import java.util.List;


public class UserAdapter extends RecyclerView.Adapter<UserAdapter.EntryInfoVH> implements Filterable {
    private Context mContext;
    private List<UserDirectory> mEntryList;
    private List<UserDirectory> mOriginalValues;
    private CardActionListener mListener;
    public UserAdapter(Context mContext, List<UserDirectory> mEntryList) {
        this.mContext = mContext;
        this.mEntryList = mEntryList;
    }

    public void updateResult(List<UserDirectory> mEntryList) {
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
        UserDirectory Complain = mEntryList.get(position);
        if (Complain != null){
            infoVH.mName.setText(Complain.getName());
            infoVH.mPost.setText(Complain.getPost()+(Complain.getCug()!=""?" सी.यू.जी :"+ Complain.getCug():""));
            infoVH.mThana.setText(Complain.getThana_id());
            infoVH.mTelO.setText((Complain.getTel_o()!=""?"कार्यालय दूरभाष :"+Complain.getTel_o():""));
            infoVH.mTelR.setText((Complain.getTel_r()!=""?"निवास दूरभाष :"+Complain.getTel_r():""));
            infoVH.mTelM.setText((Complain.getMob()!=""?"मोबाइल नंबर:"+Complain.getMob():""));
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
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();
                List<UserDirectory> FilteredArrList = new ArrayList<UserDirectory>();
                if (mOriginalValues == null) {
                    mOriginalValues = new ArrayList<UserDirectory>(mEntryList);
                }
                if (constraint == null || constraint.length() == 0) {
                    results.count = mOriginalValues.size();
                    results.values = mOriginalValues;
                } else {
                    constraint = constraint.toString().toLowerCase();
                    for (int i = 0; i < mOriginalValues.size(); i++) {
                        String data = mOriginalValues.get(i).getCug();
                        String data1 = mOriginalValues.get(i).getMob();
                        String data2 = mOriginalValues.get(i).getName();
                        if (data.toLowerCase().startsWith(constraint.toString()) || data1.toLowerCase().startsWith(constraint.toString()) ||data2.toLowerCase().startsWith(constraint.toString())) {
                            FilteredArrList.add(mOriginalValues.get(i));
                        }
                    }
                    results.count = FilteredArrList.size();
                    results.values = FilteredArrList;
                }
                return results;
            }
            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
//                mEntryList = (List<UserDirectory>) results.values;
                mEntryList.clear();
                mEntryList.addAll((List) results.values);
                notifyDataSetChanged();
            }
        };
        return filter;
    }

    public class EntryInfoVH extends RecyclerView.ViewHolder {
        TextView mName,mPost,mTelO,mTelR,mTelM,mThana;
        CardView mCardView;
        public EntryInfoVH(@NonNull View itemView) {
            super(itemView);
            mCardView = itemView.findViewById(R.id.card_id);
            mName = itemView.findViewById(R.id.tvName);
            mPost = itemView.findViewById(R.id.tvPost);
            mTelO = itemView.findViewById(R.id.tvTelO);
            mTelR = itemView.findViewById(R.id.tvTelR);
            mTelM = itemView.findViewById(R.id.tvTelM);
            mThana = itemView.findViewById(R.id.tvthana);
            mTelM.setOnClickListener(v->{
                Commons.callNumber(mContext,mTelM.getText().toString());
            });
            mTelO.setOnClickListener(v->{
                Commons.callNumber(mContext,mTelO.getText().toString());
            });
            mTelR.setOnClickListener(v->{
                Commons.callNumber(mContext,mTelR.getText().toString());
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

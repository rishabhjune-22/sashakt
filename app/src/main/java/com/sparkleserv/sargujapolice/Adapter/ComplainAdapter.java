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
import com.sparkleserv.sargujapolice.Models.Complain;
import com.sparkleserv.sargujapolice.R;
import java.util.ArrayList;
import java.util.List;
public class ComplainAdapter extends RecyclerView.Adapter<ComplainAdapter.EntryInfoVH> implements Filterable {
    private Context mContext;
    List<Complain> mEntryList;
    private List<Complain> mOriginalValues;
    private CardActionListener mListener;
    public ComplainAdapter(Context mContext, List<Complain> mEntryList) {
        this.mContext = mContext;
        this.mEntryList = mEntryList;
    }
    public void updateResult(List<Complain> mEntryList) {
        if (mEntryList == null) {
            this.mEntryList = new ArrayList<>();
            this.mOriginalValues = new ArrayList<>();
        } else {
            this.mEntryList = new ArrayList<>(mEntryList);
            this.mOriginalValues = new ArrayList<>(mEntryList);
        }
        notifyDataSetChanged();
    }


    @NonNull
    @Override
    public EntryInfoVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_vehicle, parent, false);
        return new EntryInfoVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryInfoVH infoVH, int position) {
        Complain Complain = mEntryList.get(position);
        if (Complain != null){
            infoVH.mDate.setText("FIR No :"+ Complain.getAck_no()+", Date : "+Complain.getReport_date());
            infoVH.mTitle.setText("Vehicle : "+ Complain.getVehicle_name()+","+Complain.getVehicle_regno()+"\n Chassis : "+Complain.getChessis_no());
            infoVH.mDesc.setText("Owner : "+ Complain.getOwner_name()+", "+(Complain.getOwner_address()!=null?Complain.getOwner_address():""));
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
                List<Complain> FilteredArrList = new ArrayList<Complain>();
                if (mOriginalValues == null) {
                    mOriginalValues = new ArrayList<Complain>(mEntryList);
                }
                if (constraint == null || constraint.length() == 0) {
                    results.count = mOriginalValues.size();
                    results.values = mOriginalValues;
                } else {
                    constraint = constraint.toString().toLowerCase();
                    for (int i = 0; i < mOriginalValues.size(); i++) {
                        String data = mOriginalValues.get(i).getAck_no();
                        String data1 = mOriginalValues.get(i).getVehicle_regno();
                        String data2 = mOriginalValues.get(i).getChessis_no();
                        if (data.toLowerCase().contains(constraint.toString()) || data1.toLowerCase().contains(constraint.toString()) ||data2.toLowerCase().contains(constraint.toString())) {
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
                //mEntryList = (List<Complain>) results.values;
                mEntryList = new ArrayList<>();
                if (results.values != null) {
                    mEntryList.addAll((List<Complain>) results.values);
                }
                notifyDataSetChanged();

            }

        };
        return filter;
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
    public Complain getItem(int position) {
        if (mEntryList != null && position >= 0 && position < mEntryList.size()) {
            return mEntryList.get(position);
        }
        return null;
    }

}

package com.sparkleserv.sargujapolice.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.sparkleserv.sargujapolice.Models.MemberInfo;
import com.sparkleserv.sargujapolice.R;

import java.util.List;


public class MemberListAdapter extends RecyclerView.Adapter<MemberListAdapter.EntryInfoVH> {
    private Context mContext;
    private List<MemberInfo> mEntryList;
    private CardView mCardView;
    public MemberListAdapter(Context mContext, List<MemberInfo> mEntryList) {
        this.mContext = mContext;
        this.mEntryList = mEntryList;
    }

    public void updateResult(List<MemberInfo> mEntryList) {
        this.mEntryList = mEntryList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EntryInfoVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_memberlist, parent, false);
        return new EntryInfoVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryInfoVH infoVH, int position) {
        MemberInfo entryInfo = mEntryList.get(position);
        if (entryInfo != null){
            String gender="";
            String mY="";
            if(entryInfo.getGender()=="F"){
                gender="महिला";
            }else if (entryInfo.getGender()=="M"){
                gender="पुरुष";
            }else if (entryInfo.getGender()=="T"){
                gender="अन्य";
            }
            mY= (entryInfo.getMigrated_with_family()=="Y"?"हाँ":"नहीं");
            infoVH.tvTitle.setText((position+1)+". "+entryInfo.getFull_name());
            infoVH.tvDesc.setText(entryInfo.getAge()+" वर्ष, "+ gender+" , मुखिया से संबंध  : "+entryInfo.getRelation_with_mukhiya()+" \n"+"पिता का नाम : "+entryInfo.getFather_husband_name()+" \n"+" साथ पलायन किया : "+mY);
            infoVH.tvDate.setText(entryInfo.getAge()+" वर्ष, "+ gender+" , मुखिया से संबंध  : "+entryInfo.getRelation_with_mukhiya()+" \n"+"पिता का नाम : "+entryInfo.getFather_husband_name()+" \n"+" साथ पलायन किया : "+mY);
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
        TextView tvTitle,tvDesc,tvDate;
        public EntryInfoVH(@NonNull View itemView) {
            super(itemView);
            mCardView = itemView.findViewById(R.id.card_id);
            tvTitle= itemView.findViewById(R.id.tvTitle);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }//end
    public void setBackGround(){
        mCardView.setCardBackgroundColor(ContextCompat.getColor(mContext,R.color.purple_200));
    }

}

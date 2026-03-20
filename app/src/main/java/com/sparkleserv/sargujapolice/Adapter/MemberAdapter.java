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



public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.EntryInfoVH> {
    private Context mContext;
    private List<MemberInfo> mEntryList;
    private CardView mCardView;
    public MemberAdapter(Context mContext, List<MemberInfo> mEntryList) {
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
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_members, parent, false);
        return new EntryInfoVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryInfoVH infoVH, int position) {
        MemberInfo entryInfo = mEntryList.get(position);
        if (entryInfo != null){
            String gender="";
            if(entryInfo.getGender()=="F"){
                gender="महिला";
            }else if (entryInfo.getGender()=="M"){
                gender="पुरुष";
            }else if (entryInfo.getGender()=="T"){
                gender="अन्य";
            }
            infoVH.mGramMembers.setText(entryInfo.getAge()+" वर्ष, उम्र : "+ gender+" , मुखिया से संबंध  :"+entryInfo.getRelation_with_mukhiya());
            infoVH.mName.setText(""+entryInfo.getFull_name());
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
        TextView mGramMembers,mName;
        public EntryInfoVH(@NonNull View itemView) {
            super(itemView);
            mCardView = itemView.findViewById(R.id.card_id);
            mGramMembers= itemView.findViewById(R.id.tvGramMembers);
            mName = itemView.findViewById(R.id.tvName);
        }
    }//end
    public void setBackGround(){
        mCardView.setCardBackgroundColor(ContextCompat.getColor(mContext,R.color.purple_200));
    }

}

package com.sparkleserv.sargujapolice.Adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.sparkleserv.sargujapolice.CivilianLoginFragment;
import com.sparkleserv.sargujapolice.PoliceLoginFragment;

public class LoginPagerAdapter   extends FragmentStateAdapter {


    public LoginPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }
    @NonNull
    @Override
    public Fragment createFragment(int position) {

       switch (position){
           case 0:
               return new CivilianLoginFragment();

          case 1:
              return new PoliceLoginFragment();

           default:
               return new CivilianLoginFragment();

       }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}

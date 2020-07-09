package com.hcl.demo.myownalexa;


import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

/**
 * A simple {@link Fragment} subclass.
 */
public class NavigationFragment extends Fragment {

    private ActionBarDrawerToggle mDrawerToggle;
    private DrawerLayout mDrawerLayout;
    private boolean Boollogout = false, BoolLogin = false, BoolSettings = false, BoolConnect = false,Boolabout = false;

    public static final String KEY_USER_LEARNED_DRAWER="user_learned_drawer";

    //this variable indicates that the user is aware of the drawer existence or not
    private boolean mUserLearnedDrawer;
    //indicates whether the drawer is pulled out the first time or the screen is rotated
    private boolean mFromSavedInstanceState;

    public NavigationFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
       // mUserLearnedDrawer = Boolean.valueOf(readFromPreferences(getActivity(),KEY_USER_LEARNED_DRAWER,"false"));
        if(savedInstanceState!=null) {
            mFromSavedInstanceState=true;
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View layout = inflater.inflate(R.layout.fragment_navigation_fragment, container, false);
        LinearLayout logoutavs = layout.findViewById(R.id.logoutavs);
        logoutavs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Boollogout = true;
                mDrawerLayout.closeDrawers();
            }
        });

        LinearLayout login = layout.findViewById(R.id.login);
        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                BoolLogin = true;
                mDrawerLayout.closeDrawers();
                // Toast.makeText(getContext(), "login", Toast.LENGTH_SHORT).show();

            }
        });

//        LinearLayout settings = layout.findViewById(R.id.settings);
//        settings.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                BoolSettings = true;
//                mDrawerLayout.closeDrawers();
//
//            }
//        });

        LinearLayout connect = layout.findViewById(R.id.connect);
        connect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                BoolConnect = true;
                mDrawerLayout.closeDrawers();

            }
        });
        LinearLayout about = layout.findViewById(R.id.about);
        about.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Boolabout = true;
                mDrawerLayout.closeDrawers();

            }
        });

        return layout;
    }

    public void setUp(int fragmentId,DrawerLayout drawerLayout,Toolbar toolbar) {
        View containerView = getActivity().findViewById(fragmentId);
        mDrawerLayout = drawerLayout;
        mDrawerToggle = new ActionBarDrawerToggle(getActivity(),drawerLayout,toolbar,R.string.navigation_drawer_open,R.string.navigation_drawer_close){
            @Override
            public void onDrawerOpened(View drawerView) {
                super.onDrawerOpened(drawerView);
                if(!mUserLearnedDrawer) {
                    mUserLearnedDrawer = true;
                    //saveToPreferences(getActivity(),KEY_USER_LEARNED_DRAWER, String.valueOf(mUserLearnedDrawer));
                }
                getActivity().invalidateOptionsMenu();
            }
            @Override
            public void onDrawerClosed(View drawerView) {
                super.onDrawerClosed(drawerView);
                Intent i = new Intent(getActivity(), login.class);
                if(BoolSettings) {
                    BoolSettings = false;
                    i.putExtra("callbackId",0);
                    startActivity(i);
                } else if (BoolConnect) {
                    BoolConnect = false;
                    i.putExtra("callbackId",1);
                    startActivity(i);
                } else if (BoolLogin) {
                    BoolLogin = false;
                    Intent x = new Intent(getActivity(), DeviceListActivity.class);
                    //Intent x = new Intent(getActivity(), Introductionscreen.class);
                    x.putExtra("Induction",100);
                    startActivity(x);
                }
                else if (Boollogout) {
                    Boollogout = false;
                    Intent logoutintent = new Intent(getActivity(), Introductionscreen.class);
                    logoutintent.putExtra("logout",200);
                    startActivity(logoutintent);
                }
                else if (Boolabout) {
                    Intent aboutintent = new Intent(getActivity(), aboutActivity.class);
                    Boolabout = false;
                    startActivity(aboutintent);
                }
                getActivity().invalidateOptionsMenu();
            }
        };
//        if(!mFromSavedInstanceState && !mUserLearnedDrawer) {  //open drawer by default
//            mDrawerLayout.openDrawer(containerView);
//        }
        mDrawerToggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.white));
        mDrawerLayout.setDrawerListener(mDrawerToggle);
        // mDrawerToggle.syncState();
        mDrawerLayout.post(new Runnable() {
            @Override
            public void run() {
                mDrawerToggle.syncState();
            }
        });
    }

}

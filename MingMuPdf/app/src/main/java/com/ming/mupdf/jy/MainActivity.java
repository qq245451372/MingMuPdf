package com.ming.mupdf.jy;

import android.Manifest;
import android.app.SearchManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import android.support.annotation.NonNull;
import android.support.design.widget.Snackbar;
import android.support.design.widget.TabLayout;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.SearchView;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;


import com.ming.mupdf.jy.common.Constant;
import com.ming.mupdf.jy.common.MyEvent;
import com.ming.mupdf.jy.ui.main.SectionsPagerAdapter;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

public class MainActivity extends AppCompatActivity {
    private SearchView searchView = null;
    private ViewPager viewPager;
    private MenuItem searchmenuItem;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

//        if (getSupportActionBar() != null) {
//            getSupportActionBar().hide();
//        }


        EventBus.getDefault().register(this);//订阅

        SectionsPagerAdapter sectionsPagerAdapter = new SectionsPagerAdapter(this, getSupportFragmentManager());
        viewPager = findViewById(R.id.view_pager);
        viewPager.setAdapter(sectionsPagerAdapter);

        TabLayout tabs = findViewById(R.id.tabs);
        tabs.setupWithViewPager(viewPager);
//        FloatingActionButton fab = findViewById(R.id.fab);
//
//        fab.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
//                        .setAction("Action", null).show();
//            }
//        });


        viewPager.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int i, float v, int i1) {

            }

            @Override
            public void onPageSelected(int i) {
                System.out.println("onPageSelected   "+i);
//                if (searchmenuItem !=null)
//                {
//                    searchmenuItem.setVisible(i == 1);
//                }
//                if (searchView !=null)
//                {
//                    if(i == 1)
//                    {
//                        searchView.setVisibility(View.VISIBLE);
//                    }
//                    else
//                    {
//                        searchView.setVisibility(View.GONE);
//                    }
//
//                }
            }

            @Override
            public void onPageScrollStateChanged(int i) {

            }
        });


        requestPermission();

    }

    public void requestPermission()
    {
        if (shouldAskPermission())
        {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
            {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this,Manifest.permission.READ_EXTERNAL_STORAGE))
                {
                    //用户在对话框中拒绝权限，并没有选中“Never ask again”选项
                    ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},1);
                }
                else
                {
                    if(isFirstTimeAsking(Manifest.permission.READ_EXTERNAL_STORAGE))
                    {
                        Toast.makeText(this,"第一次申请权限",Toast.LENGTH_SHORT).show();
                        firstTimeAsking(Manifest.permission.READ_EXTERNAL_STORAGE,false);
                        ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},1);
                    }
                    else
                    {
                        Toast.makeText(this,"权限之前被拒绝，并且用户选择不再申请",Toast.LENGTH_SHORT).show();
                    }
                }
            }
            else {
                //权限已经申请过，执行相关操作
                Toast.makeText(this, "权限已申请", Toast.LENGTH_SHORT).show();
            }
        }
        else
        {
            //版本低于23,不需要动态请求权限
        }
    }

    public void firstTimeAsking(String permission,boolean isFirstTime)
    {
        SharedPreferences sp = this.getSharedPreferences("MYPDF", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        editor.putBoolean(permission,isFirstTime);
        editor.commit();
    }

    public boolean isFirstTimeAsking(String permission)
    {
        SharedPreferences sp = this.getSharedPreferences("MYPDF", Context.MODE_PRIVATE);
        return sp.getBoolean(permission,true);
    }

    public static boolean shouldAskPermission()
    {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        System.out.println("onRequestPermissionsResult");
        if (grantResults != null)
        {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED)
            {
                EventBus.getDefault().post(new MyEvent(Constant.REFRESH,0));
            }

        }
        else
        {
            System.out.println("11111111111111");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);//解除订阅
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getMsgEvent(MyEvent reponse){
        if(reponse.getEid() == Constant.TIPS)
        {
            if (viewPager.getCurrentItem() == 1)
            Snackbar.make(getWindow().getDecorView(), String.format("搜索到%d份pdf文档",reponse.getCount()), Snackbar.LENGTH_LONG)
                    .setAction("Action", null).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        MenuItem menuItem = menu.findItem(R.id.action_search);
        searchmenuItem = menuItem;
        SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);

        searchView = (SearchView) menuItem.getActionView();
//        menuItem.setVisible(false);
        //默认就是搜索框展开
        searchView.setIconified(false);
        searchView.setQueryHint("");
        //一直都是搜索框，搜索图标在输入框左侧（默认是内嵌的）
        searchView.setIconifiedByDefault(false);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            //文字输入完成，提交的回调
            @Override
            public boolean onQueryTextSubmit(String s) {
                System.out.println("onQueryTextSubmit   "+s);
                EventBus.getDefault().post(new MyEvent(Constant.SEARCH,s));
                return false;
            }

            //输入文字发生改变
            @Override
            public boolean onQueryTextChange(String s) {
                System.out.println("onQueryTextChange   "+s);
                EventBus.getDefault().post(new MyEvent(Constant.SEARCH,s));
                return false;
            }
        });

        //点击搜索图标，搜索框展开时的回调
        searchView.setOnSearchClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                System.out.println("setOnSearchClickListener");
            }
        });

        menuItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem item) {
                System.out.println("onMenuItemActionExpand222222");
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(MenuItem item) {
                //TODO 添加关闭事件
                System.out.println("onMenuItemActionCollapse1111111");
                EventBus.getDefault().post(new MyEvent(Constant.SEARCH,""));
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
//        if (id == R.id.action_settings) {
//            Toast.makeText(this,"这里是设置",Toast.LENGTH_SHORT).show();
//            return true;
//        }

        return super.onOptionsItemSelected(item);
    }

    public void searchClick(View view) {

    }
}



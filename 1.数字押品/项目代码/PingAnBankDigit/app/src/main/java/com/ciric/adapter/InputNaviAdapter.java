package com.ciric.adapter;

import java.util.HashMap;
import java.util.List;

import com.ciric.activity.R;
import com.ciric.bean.InputTaskBean;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ListView;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.TextView;
  public  class InputNaviAdapter extends BaseAdapter {
            public static HashMap<Integer, Boolean> isSelected;
            private Context context = null;
            private LayoutInflater inflater = null;
            private List<InputTaskBean> list = null;
            
           
            
//任务号     list对象
            public InputNaviAdapter(Context context, List<InputTaskBean> list) {
                    this.context = context;
                    this.list = list;
                    inflater = LayoutInflater.from(context);
                    init();
            }
            
            //返回当前绑定的任务
            public  List<InputTaskBean> getNowTasks(){
            	return this.list;
            }
            
            // 初始化 设置所有checkbox都为已经选择
            public void init() {
                    isSelected = new HashMap<Integer, Boolean>();
                    for (int i = 0; i < list.size(); i++) {
                            isSelected.put(i, true);
                    }
            }

            public int getCount() {
                    return list.size();
            }

            public Object getItem(int arg0) {
                    return list.get(arg0);
            }

            public long getItemId(int arg0) {
                    return 0;
            }

            public View getView(final int position, View view, ViewGroup arg2) {
                   if (view == null) {
                          view =View.inflate(context, R.layout.input_navi_item, null);
                        }
                   InputTaskBean navi=list.get(position);
                   TextView task_no=(TextView)view.findViewById(R.id.text_task_no);
                   
                   TextView task_no_state=(TextView)view.findViewById(R.id.text_task_no_state);
                   
                   TextView plan_total=(TextView)view.findViewById(R.id.text_tab_total);
                   TextView un_deal=(TextView)view.findViewById(R.id.text_un_deal);
                   final CheckBox cb=(CheckBox)view.findViewById(R.id.checkbox_show);
                   cb.setOnCheckedChangeListener(new OnCheckedChangeListener()
                   {
 
					public void onCheckedChanged(CompoundButton arg0,
							boolean arg1) {
						boolean b=cb.isChecked();
						isSelected.put(position,b);
					}
                   });
                   
                   task_no.setText(navi.getTask_no());
                   
                   task_no_state.setText(navi.getTask_no_state());
                   
                   plan_total.setText(navi.getInputs().size()+"");
                   un_deal.setText(navi.getUnDeal());
                   cb.setChecked(isSelected.get(position));
                   return view;
            }
            
           
    }
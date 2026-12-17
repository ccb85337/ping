/**
 *
 */
package com.ciric.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.Window;
import android.widget.ListView;

import com.ciric.activity.R;
import com.ciric.adapter.AccAdapter;
import com.ciric.adapter.AccApplyListAdapter;
import com.ciric.adapter.AccDestroyAdapter;
import com.ciric.adapter.BillAdapter;
import com.ciric.adapter.InventoryTaskAdapter;
import com.ciric.bean.Account;
import com.ciric.bean.Apply;
import com.ciric.bean.CheckPlanTaskBean;
import com.ciric.module.piaoju.extend.Bill2Adapter;
import com.ciric.module.piaoju.extend.InventoryTaskAdapter2;
import com.ciric.module.publicloan.PLInventoryTaskAdapter;
import com.tangjn.mydialog.DialogConfirm;

/**
 * this class contain some useful method,that can be used by other method.
 * <p>
 *
 * @author tangjn
 *         </p>
 *         <p>
 * @date 2016-4-11
 *       </p>
 */
public class CommonUtil {
    /***
     * this method used to sort [Apply] list
     * <p>
     * @author tangjn
     * </p>
     * <p>
     * @date 2016-4-11
     * </p>
     *
     * @param ctx
     * @param accList
     * @param accAdapter
     * @param applies
     * @param isScanedUp
     */
    public static void sortApplyList(Context ctx, ListView accList,
                                     AccApplyListAdapter accAdapter, ArrayList<Apply> applies,
                                     boolean isScanedUp) {
        final boolean scanedUp = isScanedUp;
        if (applies == null) {
            // do nothing
        } else {
            Collections.sort(applies, new Comparator<Apply>() {
                public int compare(Apply arg0, Apply arg1) {
                    if (scanedUp) {
                        // 升序
                        return arg0.getApplyState().compareTo(
                                arg1.getApplyState());
                    } else {
                        // 降序
                        return arg1.getApplyState().compareTo(
                                arg0.getApplyState());
                    }
                }
            });
            // 刷新
            accAdapter = new AccApplyListAdapter(ctx, applies);
            accList.setAdapter(accAdapter);
            accAdapter.notifyDataSetChanged();
        }
    }

    /***
     * sort accounts-list
     * <p>@author tangjn</p>
     * <p>@date 2016-4-12</p>
     * @param ctx
     * @param accList
     * @param accAdapter
     * @param accounts
     * @param isScanedUp
     */
    public static void sortAccountList(Context ctx, ListView accList,
                                       AccAdapter accAdapter, ArrayList<Account> accounts,
                                       boolean isScanedUp) {
        final boolean scanedUp = isScanedUp;
        if (accounts == null) {
            // do nothing
        } else {
            // 对tagsLVNoFinishList里面的标签进行排序
            Collections.sort(accounts, new Comparator<Account>() {
                public int compare(Account arg0, Account arg1) {
                    if (scanedUp) {
                        // 升序
                        return arg0.getState().compareTo(arg1.getState());
                    } else {
                        // 降序
                        return arg1.getState().compareTo(arg0.getState());
                    }
                }
            });
            // 刷新
            accAdapter = new AccAdapter(ctx, accounts);
            accList.setAdapter(accAdapter);// 绑定适配器
            accAdapter.notifyDataSetChanged();
        }
    }

    public static void sortBillList(Context ctx, ListView accList,
                                    BillAdapter accAdapter, ArrayList<Account> accounts,
                                    boolean isScanedUp) {
        final boolean scanedUp = isScanedUp;
        if (accounts == null) {
            // do nothing
        } else {
            // 对tagsLVNoFinishList里面的标签进行排序
            Collections.sort(accounts, new Comparator<Account>() {
                public int compare(Account arg0, Account arg1) {
                    if (scanedUp) {
                        // 升序
                        return arg0.getState().compareTo(arg1.getState());
                    } else {
                        // 降序
                        return arg1.getState().compareTo(arg0.getState());
                    }
                }
            });
            // 刷新
            accAdapter = new BillAdapter(ctx, accounts);
            accList.setAdapter(accAdapter);// 绑定适配器
            accAdapter.notifyDataSetChanged();
        }
    }

    public static void sortBill2List(Context ctx, ListView accList,
                                     Bill2Adapter accAdapter, ArrayList<Account> accounts,
                                     boolean isScanedUp) {
        final boolean scanedUp = isScanedUp;
        if (accounts == null) {
            // do nothing
        } else {
            // 对tagsLVNoFinishList里面的标签进行排序
            Collections.sort(accounts, new Comparator<Account>() {
                public int compare(Account arg0, Account arg1) {
                    if (scanedUp) {
                        // 升序
                        return arg0.getState().compareTo(arg1.getState());
                    } else {
                        // 降序
                        return arg1.getState().compareTo(arg0.getState());
                    }
                }
            });
            // 刷新
            accAdapter = new Bill2Adapter(ctx, accounts);
            accList.setAdapter(accAdapter);// 绑定适配器
            accAdapter.notifyDataSetChanged();
        }
    }

    /***
     * show confirm dialog when call this method
     * <p>@author tangjn</p>
     * <p>@date 2016-4-12</p>
     * @param ctx
     * @param message
     */
    public static void showConfirmDialog(Context ctx, String message) {
        final DialogConfirm dialogConfirm = new DialogConfirm(ctx, 0.98, 0.8);
        dialogConfirm.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialogConfirm.setCancelable(false);
        dialogConfirm.show();
        dialogConfirm.setInfo(message);
        dialogConfirm.setOnClicklistener(new DialogConfirm.OnClickListener() {
            public void ok() {
                //close dialog
                dialogConfirm.dismiss();
            }

            public void cancle() {
                //close dialog
                dialogConfirm.dismiss();
            }

        });
    }

    /***
     * check if is all the tags had been binded (import only).
     * <p>@author tangjn</p>
     * <p>@date 2016-4-12</p>
     * @param accounts
     * @return
     */
    public static boolean checkIfBindedAll(ArrayList<Account> accounts) {
        boolean isAll = true;
        if (accounts == null) {
            //do nothing
            return false;
        }
        for (int i = 0; i < accounts.size(); i++) {
            Account acc = accounts.get(i);
            Log.e(String.valueOf(i) + ":" + acc.getRfid_code(), acc.getState());
            if ("已扫描".equals(acc.getState()) || "待处理".equals(acc.getState())) {
                isAll = false;
            }
        }
        return isAll;
    }

    /****
     * check if is all the tags had been scaned(export only)
     * <p>@author tangjn</p>
     * <p>@date 2016-4-12</p>
     * @param accounts
     * @return
     */
    public static boolean checkIfScanedAll(ArrayList<Account> accounts) {
        boolean isAll = true;
        if (accounts == null) {
            //do nothing
            return false;
        }
        for (int i = 0; i < accounts.size(); i++) {
            Account acc = accounts.get(i);
            Log.e(String.valueOf(i) + ":" + acc.getRfid_code(), acc.getState());
            if ("待处理".equals(acc.getState())) {
                isAll = false;
            }
        }
        return isAll;
    }

    /*****
     *
     * <p>@author tangjn</p>
     * <p>@date 2016-4-20</p>
     * @param ctx
     * @param accList
     * @param accAdapter
     * @param accounts
     * @param isScanedUp
     */
    public static void sortDesAccountList(Context ctx, ListView accList,
                                          AccDestroyAdapter accAdapter, ArrayList<Account> accounts,
                                          boolean isScanedUp) {
        final boolean scanedUp = isScanedUp;
        if (accounts == null) {
            // do nothing
        } else {
            // 对tagsLVNoFinishList里面的标签进行排序
            Collections.sort(accounts, new Comparator<Account>() {
                public int compare(Account arg0, Account arg1) {
                    if (scanedUp) {
                        // 升序
                        return arg0.getState().compareTo(arg1.getState());
                    } else {
                        // 降序
                        return arg1.getState().compareTo(arg0.getState());
                    }
                }
            });
            // 刷新
            accAdapter = new AccDestroyAdapter(ctx, accounts);
            accList.setAdapter(accAdapter);// 绑定适配器
            accAdapter.notifyDataSetChanged();
        }
    }

    public static void sortInventoryTaskList(Context ctx, ListView accList,
                                             InventoryTaskAdapter accAdapter, ArrayList<CheckPlanTaskBean> applies,
                                             boolean isScanedUp) {
        final boolean scanedUp = isScanedUp;
        if (applies == null) {
            // do nothing
        } else {
            Collections.sort(applies, new Comparator<CheckPlanTaskBean>() {
                public int compare(CheckPlanTaskBean arg0, CheckPlanTaskBean arg1) {
                    if (scanedUp) {
                        // 升序
                        return arg0.getPlan_state().compareTo(
                                arg1.getPlan_state());
                    } else {
                        // 降序
                        return arg1.getPlan_state().compareTo(
                                arg0.getPlan_state());
                    }
                }
            });
            // 刷新
            accAdapter = new InventoryTaskAdapter(ctx, applies);
            accList.setAdapter(accAdapter);
            accAdapter.notifyDataSetChanged();
        }
    }


    /********
     * 五期票据
     * <p>@author tangjn</p>
     * <p>@date 2017-3-14</p>
     * @param ctx
     * @param accList
     * @param accAdapter
     * @param applies
     * @param isScanedUp
     */
    public static void sortInventoryTaskList2(Context ctx, ListView accList,
                                              InventoryTaskAdapter2 accAdapter, ArrayList<CheckPlanTaskBean> applies,
                                              boolean isScanedUp) {
        final boolean scanedUp = isScanedUp;
        if (applies == null) {
            // do nothing
        } else {
            Collections.sort(applies, new Comparator<CheckPlanTaskBean>() {
                public int compare(CheckPlanTaskBean arg0, CheckPlanTaskBean arg1) {
                    if (scanedUp) {
                        // 升序
                        return arg0.getPlan_state().compareTo(
                                arg1.getPlan_state());
                    } else {
                        // 降序
                        return arg1.getPlan_state().compareTo(
                                arg0.getPlan_state());
                    }
                }
            });
            // 刷新
            accAdapter = new InventoryTaskAdapter2(ctx, applies);
            accList.setAdapter(accAdapter);
            accAdapter.notifyDataSetChanged();
        }
    }


    /********
     * 6期公贷
     * <p>@author tangjn</p>
     * <p>@date 2017-3-14</p>
     * @param ctx
     * @param accList
     * @param accAdapter
     * @param applies
     * @param isScanedUp
     */
    public static ArrayList<CheckPlanTaskBean> sortInventoryTaskListPL(Context ctx, ListView accList,
                                                                       PLInventoryTaskAdapter accAdapter, ArrayList<CheckPlanTaskBean> applies,
                                                                       boolean isScanedUp) {
        final boolean scanedUp = isScanedUp;
        if (applies == null) {
            // do nothing
			return null;
        } else {
        	new Thread(new Runnable() {
				@Override
				public void run() {
					Collections.sort(applies, new Comparator<CheckPlanTaskBean>() {
						public int compare(CheckPlanTaskBean arg0, CheckPlanTaskBean arg1) {
							if (scanedUp) {
								// 升序
								return arg0.getPlan_state().compareTo(
										arg1.getPlan_state());
							} else {
								// 降序
								return arg1.getPlan_state().compareTo(
										arg0.getPlan_state());
							}
						}
					});
				}
			}).start();


            return applies;
            // 刷新
//			accAdapter = new PLInventoryTaskAdapter(ctx, applies);
//			accList.setAdapter(accAdapter);
//			accAdapter.notifyDataSetChanged();

        }
    }

}

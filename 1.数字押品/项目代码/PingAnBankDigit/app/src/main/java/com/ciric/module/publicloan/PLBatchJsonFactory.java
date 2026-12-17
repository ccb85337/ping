//package com.ciric.module.publicloan;
//
//import android.content.Context;
//import android.os.Handler;
//import android.os.Message;
//import android.util.Log;
//
////import com.ciric.bean.PLBatchTaskBean;
//
//import org.json.JSONArray;
//import org.json.JSONObject;
//
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.LinkedHashMap;
//
//public class PLBatchJsonFactory {
//    private Handler handler;
//    private Context context;
//    private int callback;
//
//
//    public PLBatchJsonFactory()
//    {
//        super();
//    }
//
//    public PLBatchJsonFactory(Context mcontxt, Handler mhandler, int mcallback)
//    {
//        this.handler = mhandler;
//        this.context = mcontxt;
//        this.callback = mcallback;
//    }
//
//    public void callBack_getAddInList(final String json)
//    {
//        new Thread()
//        {
//            public void run()
//            {
//                // TODO Auto-generated method stub
//                super.run();
////				ArrayList<CommenBean> list = new ArrayList<CommenBean>();
//                LinkedHashMap<String, PLBatchTaskBean> map = new LinkedHashMap<String,PLBatchTaskBean>();
//                try
//                {
//                    JSONObject obj = new JSONObject(json);
//                    String retvalue = obj.getString("retvalue");
//                    String msg = obj.getString("msg");
//                    String tran_time = obj.getString("trantime");
//                    JSONArray applys = obj.getJSONArray("applys");
//                    if (applys.length() > 0)
//                    {
//                        for (int i = 0; i < applys.length(); i++)
//                        {
//                            JSONObject objApply = applys.getJSONObject(i);
//                            String taskId = !objApply.isNull("taskId")?objApply.getString("taskId"):"null";
//                            String taskType = !objApply.isNull("taskType")?objApply.getString("taskType"):"null";
//                            PLBatchTaskBean plBatchTaskBean = new PLBatchTaskBean();
//                            //状态
////                            plBatchTaskBean.setSelect(false);
////                            plBatchTaskBean.setScaned(false);
////                            plBatchTaskBean.setBind(false);
//                            plBatchTaskBean.setTab_state("0");
//                            plBatchTaskBean.setTaskId(taskId);
//                            map.put(taskId,plBatchTaskBean);
//                        }
//
//                    } else
//                    {
//                        Log.e("error", "集合为空");
//                        map=null;
//                    }
//                    // 将数据返回到主线程中
//                    Message mm = new Message();
//                    mm.what = callback;
//                    mm.obj = map;
//                    handler.sendMessage(mm);
//
//                    // 打印日志
//                    Log.e("retvalue", retvalue);
//                    Log.e("msg", msg);
//                    Log.e("tran_time", tran_time);
//                    Log.e("applys", applys.toString());
//                } catch (Exception e)
//                {
//                    e.printStackTrace();
//                }
//            }
//        }.start();
//    }
//
//    public void callBack_getAddInTask(final String json)
//    {
//        new Thread()
//        {
//            public void run()
//            {
//                // TODO Auto-generated method stub
//                super.run();
////				ArrayList<CommenBean> list = new ArrayList<CommenBean>();
//                LinkedHashMap<String,CommenBean> map = new LinkedHashMap<String,CommenBean>();
//                try
//                {
//                    Log.e("json",json);
//                    JSONObject obj = new JSONObject(json);
//                    String retvalue = obj.getString("retvalue");
//                    String msg = obj.getString("msg");
//                    String tran_time = obj.getString("trantime");
//                    JSONArray applys = obj.getJSONArray("applys");
//                    if (applys.length() > 0)
//                    {
//                        for (int i = 0; i < applys.length(); i++)
//                        {
//                            JSONObject objApply = applys.getJSONObject(i);
//                            String taskId = !objApply.isNull("taskId")?objApply.getString("taskId"):"null";
//                            String taskType = !objApply.isNull("taskType")?objApply.getString("taskType"):"null";
//                            String rfidCode = !objApply.isNull("rfidCode")?objApply.getString("rfidCode"):"null";
////							String rfidCode = "079820230227000008";
//                            String mortgageCode = !objApply.isNull("mortgageCode")?objApply.getString("mortgageCode"):"null";// 票据号
//                            String borrower = !objApply.isNull("custName")?objApply.getString("custName"):"null";// 借款人
//                            String proveNum = !objApply.isNull("proveNum")?objApply.getString("proveNum"):"null";// 权证数量
//                            String proveNo = !objApply.isNull("proveNo")?objApply.getString("proveNo"):"null";// 权证编号
//                            String closeBagId = !objApply.isNull("closeBagId")?objApply.getString("closeBagId"):"null";// 权证封包编号
//                            String ownerName = !objApply.isNull("ownerName")?objApply.getString("ownerName"):"null";// 抵押/出质人名称
//                            String proveType = !objApply.isNull("proveType")?objApply.getString("proveType"):"null";// 权证类型
//                            CommenBean cb = new CommenBean();
//                            //状态
//                            cb.setSelect(false);
//                            cb.setScaned(false);
//                            cb.setBind(false);
//                            cb.setStatus("待处理");
//
//                            cb.setPlanid(taskId);
//                            cb.setEpccode(rfidCode);
//                            cb.setFileno(mortgageCode);
//                            cb.setBorrower(borrower);
//                            cb.setProveNum(proveNum);
//                            cb.setProveNo(proveNo);
//                            cb.setCloseBagId(closeBagId);
//                            cb.setOwnerName(ownerName);
//                            cb.setProveType(proveType);
//                            cb.setPosition("");
//
//                            map.put(rfidCode,cb);
//                        }
//                        Message mm = new Message();
//                        mm.what = callback;
//                        mm.obj = map;
//                        handler.sendMessage(mm);
//                    } else
//                    {
//                        Log.e("error", "集合为空");
//                    }
//                    Log.e("retvalue", retvalue);
//                    Log.e("msg", msg);
//                    Log.e("tran_time", tran_time);
//                    Log.e("applys", applys.toString());
//                } catch (Exception e)
//                {
//                    e.printStackTrace();
//                }
//            }
//        }.start();
//    }
//
//
//
//    public ArrayList<PLDownloadReturnBean> json2Bean_ID(
//            ArrayList<String> jsons)
//    {
//        // to bean
//        ArrayList<PLDownloadReturnBean> dList = new ArrayList<PLDownloadReturnBean>();
//        Log.e("json size:",String.valueOf(jsons.size()));
//        for (int m = 0; m < jsons.size(); m++)
//        {
//            String json = jsons.get(m);
//            try
//            {
//                String retvalue = "";
//                String msg = "";
//                JSONArray plans = null;
//                JSONObject obj = new JSONObject(json);
//                if (!obj.isNull("retvalue"))
//                {
//                    retvalue = obj.getString("retvalue");
//                }
//                if (!obj.isNull("msg"))
//                {
//                    msg = obj.getString("msg");
//                }
//                if (!obj.isNull("plans"))
//                {
//                    plans = obj.getJSONArray("plans");
//                }
//                // to bean
//                ArrayList<PLDownloadPlanBean> planList = new ArrayList<PLDownloadPlanBean>();
//                if (plans.length() > 0)
//                {
//                    Log.e("plans size:",String.valueOf(plans.length()));
//                    for (int i = 0; i < plans.length(); i++)
//                    {
//                        String planid = "";
//                        String planname = "";
//                        String type = "";
//                        String number = "";
//                        String createtime = "";
//                        JSONArray pawns = null;
//                        JSONObject objApply = plans.getJSONObject(i);
//                        if (!objApply.isNull("planid"))
//                        {
//                            planid = objApply.getString("planid");
//                        }
//                        if (!objApply.isNull("planname"))
//                        {
//                            planname = objApply.getString("planname");
//                        }
////						if (!objApply.isNull("scope"))
////						{
////							scope = objApply.getString("scope");
////						}
//                        if (!objApply.isNull("type"))
//                        {
//                            type = objApply.getString("type");
//                        }
//                        if (!objApply.isNull("number"))
//                        {
//                            number = objApply.getString("number");
//                        }
//                        if (!objApply.isNull("date"))
//                        {
//                            createtime = objApply.getString("date");
//                        }
//                        if (!objApply.isNull("pawnids"))
//                        {
//                            pawns = objApply.getJSONArray("pawnids");
//                        }
//
//                        ArrayList<PLDownloadRfidCodes> rfidPositions = new ArrayList<PLDownloadRfidCodes>();
//                        for(int j=0;j<pawns.length();j++)
//                        {
//                            String rfidCode ="";
//                            String mortgageType ="";
//                            String mortgageCode ="";
//                            String storeCode = "";
//                            JSONObject objPawn = pawns.getJSONObject(j);
//                            if (!objPawn.isNull("rfidCode"))
//                            {
//                                rfidCode = objPawn.getString("rfidCode");
//                            }
//                            if (!objPawn.isNull("mortgageType"))
//                            {
//                                mortgageType = objPawn.getString("mortgageType");
//                            }
//                            if (!objPawn.isNull("mortgageCode"))
//                            {
//                                mortgageCode = objPawn.getString("mortgageCode");
//                            }
//                            if (!objPawn.isNull("storeCode"))
//                            {
//                                storeCode = objPawn.getString("storeCode");
//                            }
//
//                            PLDownloadRfidCodes prc = new PLDownloadRfidCodes();
//                            prc.setRfidCode(rfidCode);
//                            prc.setMortgageCode(mortgageCode);
//                            prc.setMortgageType(mortgageType);
//                            prc.setStoreCode(storeCode);
//                            rfidPositions.add(prc);
//                        }
//
//                        PLDownloadPlanBean plan = new PLDownloadPlanBean();
//                        plan.setPlanid(planid);
//                        plan.setPlanname(planname);
//                        plan.setType(type);
//                        plan.setDate(createtime);
//                        plan.setNumber(number);
//                        plan.setPawnids(rfidPositions);
//                        planList.add(plan);
//                    }
//                } else
//                {
//                    Log.e("error", "plan is empty");
//                }
//                Log.e("planlist size",String.valueOf(planList.size()));
//                // to bean
//                PLDownloadReturnBean id = new PLDownloadReturnBean();
//                id.setMsg(msg);
//                id.setPlans(planList);
//                id.setRetvalue(retvalue);
//                id.setTrantime(String.valueOf(new Date()));
//                dList.add(id);
//            } catch (Exception e)
//            {
//                e.printStackTrace();
//            } finally
//            {
//            }
//        }
//        return dList;
//    }
//}

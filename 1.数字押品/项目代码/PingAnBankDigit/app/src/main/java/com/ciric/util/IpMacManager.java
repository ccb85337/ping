package com.ciric.util;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

import org.apache.http.conn.util.InetAddressUtils;

import android.content.Context;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.util.Log;
import android.widget.Toast;


public class IpMacManager {
	private Context context;
	public IpMacManager(Context context)
	  {
		this.context=context;
	  }
	 public String getLocalHostIp()
	    {
	        String ipaddress = "";
	        try
	        {
	            Enumeration<NetworkInterface> en = NetworkInterface
	                    .getNetworkInterfaces();
	            // 遍历所用的网络接口
	            while (en.hasMoreElements())
	            {
	                NetworkInterface nif = en.nextElement();// 得到每一个网络接口绑定的所有ip
	                Enumeration<InetAddress> inet = nif.getInetAddresses();
	                // 遍历每一个接口绑定的所有ip
	                while (inet.hasMoreElements())
	                {
	                    InetAddress ip = inet.nextElement();
	                    if (!ip.isLoopbackAddress() && ip instanceof Inet4Address)
	                    {
	                        return ipaddress = ip.getHostAddress();
	                    }
	                }

	            }
	        }
	        catch (SocketException e)
	        {
	            Log.e("feige", "获取本地ip地址失败");
	            e.printStackTrace();
	        }
	        return ipaddress;
	    }
	    // 得到本机Mac地址
    public String getLocalMac()
	    {
	        String mac = "";
	        // 获取wifi管理器
	        WifiManager wifiMng = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
	        WifiInfo wifiInfor = wifiMng.getConnectionInfo();
	        mac = "本机的mac地址是：" + wifiInfor.getMacAddress();
	        return mac;
	    }
	

}

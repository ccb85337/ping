/**
 * 
 */
package com.ciric.module.publicloan;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import android.content.Context;
import android.widget.ListView;
/**
 * <p>
 * @author tangjn
 * </p>
 * <p>
 * @date 2017-6-28
 * </p>
 */
public class CommenSort
{
	public static void sortByScanStatus(Context ctx, ListView lv,
			PLAddInAdapter adapter, ArrayList<CommenBean> list,
			final boolean isScanedUp)
	{
		if (list != null)
		{
			Collections.sort(list, new Comparator<CommenBean>()
			{
				public int compare(CommenBean arg0, CommenBean arg1)
				{
					if (isScanedUp)
					{
						// ÉýÐò
						return arg0.getStatus().compareTo(arg1.getStatus());
					} else
					{
						// ½µÐò
						return arg1.getStatus().compareTo(arg0.getStatus());
					}
				}
			});
		}
	}

	public static void sortByBindStatus(Context ctx, ListView lv,
			PLAddInAdapter adapter, ArrayList<CommenBean> list,
			final boolean isScanedUp)
	{
		if (list != null)
		{
			Collections.sort(list, new Comparator<CommenBean>()
			{
				public int compare(CommenBean arg0, CommenBean arg1)
				{
					if (isScanedUp)
					{
						// ÉýÐò
						return String.valueOf(arg0.isBind()).compareTo(String.valueOf(arg1.isBind()));
					} else
					{
						// ½µÐò
						return String.valueOf(arg1.isBind()).compareTo(String.valueOf(arg0.isBind()));
					}
				}
			});
		}
	}
}

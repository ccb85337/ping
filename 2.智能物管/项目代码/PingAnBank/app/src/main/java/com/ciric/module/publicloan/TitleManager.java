/**
 * 
 */
package com.ciric.module.publicloan;

/**
 * <p>
 * @author tangjn
 * </p>
 * <p>
 * @date 2017-6-28
 * </p>
 */
public class TitleManager
{
	public static String getTitleNames(String type)
	{
		switch (Integer.parseInt(type))
		{
		case 1:
			return "入库";
		case 2:
			return "出库";
		case 3:
			return "借出";
		case 4:
			return "归还";
		case 5:
			return "移库";
		case 0:
			break;

		}
		return "";
	}
}

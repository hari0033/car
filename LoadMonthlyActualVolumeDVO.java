/**
 * 
 */
package com.honda.cart2.batch.dao;

import com.honda.cart2.common.dvo.AbstractDVO;

/**
 * @author VCC49890
 *
 */
public class LoadMonthlyActualVolumeDVO  extends AbstractDVO {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private String m_strKi_Year;
	private String m_strMonth;
	private String m_strPlant_Loc_Code;
	private String m_strModel_Year;
	private String m_strModel_Dev_Code;
	private String m_strModel_Type;
	private String m_strDestination;
	private String m_strMonthly_Veh_Qty;
	private String m_strModel;
	
	/**
	 * @return the m_strModel
	 */
	public String getM_strModel() {
		return m_strModel;
	}
	/**
	 * @param model the m_strModel to set
	 */
	public void setM_strModel(String model) {
		m_strModel = model;
	}
	public String getM_strKi_Year() {
		return m_strKi_Year;
	}
	public void setM_strKi_Year(String ki_Year) {
		m_strKi_Year = ki_Year;
	}
	public String getM_strMonth() {
		return m_strMonth;
	}
	public void setM_strMonth(String month) {
		m_strMonth = month;
	}
	public String getM_strPlant_Loc_Code() {
		return m_strPlant_Loc_Code;
	}
	public void setM_strPlant_Loc_Code(String plant_Loc_Code) {
		m_strPlant_Loc_Code = plant_Loc_Code;
	}
	public String getM_strModel_Year() {
		return m_strModel_Year;
	}
	public void setM_strModel_Year(String model_Year) {
		m_strModel_Year = model_Year;
	}
	public String getM_strModel_Dev_Code() {
		return m_strModel_Dev_Code;
	}
	public void setM_strModel_Dev_Code(String model_Dev_Code) {
		m_strModel_Dev_Code = model_Dev_Code;
	}
	public String getM_strModel_Type() {
		return m_strModel_Type;
	}
	public void setM_strModel_Type(String model_Type) {
		m_strModel_Type = model_Type;
	}
	public String getM_strDestination() {
		return m_strDestination;
	}
	public void setM_strDestination(String destination) {
		m_strDestination = destination;
	}
	public String getM_strMonthly_Veh_Qty() {
		return m_strMonthly_Veh_Qty;
	}
	public void setM_strMonthly_Veh_Qty(String monthly_Veh_Qty) {
		m_strMonthly_Veh_Qty = monthly_Veh_Qty;
	}
	
	

}

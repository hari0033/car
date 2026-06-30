package com.honda.cart2.dataaccess.eventcreation;

import java.util.Date;

import com.honda.cart2.common.dvo.AbstractDVO;

public class EventDetailsDVO extends AbstractDVO{
	  
	  private Date m_dateFromDCPTEffDate;
	  private String m_strPartSourceCode;
	  private Date m_dateEngDCPTEffDate;
	  private Date m_datetranDCPTEffDate;
	  private Integer m_intEventVisibleCode;
	  private Integer m_intE2EventCode;
	  private Integer m_intCalcAmortCode;
	  private Integer m_intSupCostTranCode;
	  private String m_strProductIdCode;
	  private Date m_dateCostEffDate;
	  private Date m_dateBudgetEffDate;
	  private Integer m_nBudgetMonth;
	  private String m_strAvailableActualEvents;
	  private String m_strAvailableBudgetEvents;
	  private Date m_datePhPayStartDate;
	  private Date m_datePhPayEndDate;
	  private String m_strEventDate;
	  private String m_strAvailableMonthlyEventsForIPS;
	  private String m_strAvailableIPSEventsForIPS;
	  private String m_strAvailableIPSBudgetEvents;
	  
	public Date getM_dateFromDCPTEffDate() {
		return m_dateFromDCPTEffDate;
	}
	public void setM_dateFromDCPTEffDate(Date fromDCPTEffDate) {
		m_dateFromDCPTEffDate = fromDCPTEffDate;
	}
	public String getM_strPartSourceCode() {
		return m_strPartSourceCode;
	}
	public void setM_strPartSourceCode(String partSourceCode) {
		m_strPartSourceCode = partSourceCode;
	}
	public Date getM_dateEngDCPTEffDate() {
		return m_dateEngDCPTEffDate;
	}
	public void setM_dateEngDCPTEffDate(Date engDCPTEffDate) {
		m_dateEngDCPTEffDate = engDCPTEffDate;
	}
	public Date getM_datetranDCPTEffDate() {
		return m_datetranDCPTEffDate;
	}
	public void setM_datetranDCPTEffDate(Date effDate) {
		m_datetranDCPTEffDate = effDate;
	}
	public Integer getM_intEventVisibleCode() {
		return m_intEventVisibleCode;
	}
	public void setM_intEventVisibleCode(Integer eventVisibleCode) {
		m_intEventVisibleCode = eventVisibleCode;
	}
	public Integer getM_intE2EventCode() {
		return m_intE2EventCode;
	}
	public void setM_intE2EventCode(Integer eventCode) {
		m_intE2EventCode = eventCode;
	}
	public Integer getM_intCalcAmortCode() {
		return m_intCalcAmortCode;
	}
	public void setM_intCalcAmortCode(Integer calcAmortCode) {
		m_intCalcAmortCode = calcAmortCode;
	}
	public Integer getM_intSupCostTranCode() {
		return m_intSupCostTranCode;
	}
	public void setM_intSupCostTranCode(Integer supCostTranCode) {
		m_intSupCostTranCode = supCostTranCode;
	}
	public String getM_strProductIdCode() {
		return m_strProductIdCode;
	}
	public void setM_strProductIdCode(String productIdCode) {
		m_strProductIdCode = productIdCode;
	}
	/**
	 * @return the m_dateCostEffDate
	 */
	public Date getM_dateCostEffDate() {
		return m_dateCostEffDate;
	}
	/**
	 * @param costEffDate the m_dateCostEffDate to set
	 */
	public void setM_dateCostEffDate(Date costEffDate) {
		m_dateCostEffDate = costEffDate;
	}
	/**
	 * @return the m_dateBudgetEffDate
	 */
	public Date getM_dateBudgetEffDate() {
		return m_dateBudgetEffDate;
	}
	/**
	 * @param budgetEffDate the m_dateBudgetEffDate to set
	 */
	public void setM_dateBudgetEffDate(Date budgetEffDate) {
		m_dateBudgetEffDate = budgetEffDate;
	}
	/**
	 * @return the m_nBudgetMonth
	 */
	public Integer getM_nBudgetMonth() {
		return m_nBudgetMonth;
	}
	/**
	 * @param budgetMonth the m_nBudgetMonth to set
	 */
	public void setM_nBudgetMonth(Integer budgetMonth) {
		m_nBudgetMonth = budgetMonth;
	}
	/**
	 * @return the m_strAvailableActualEvents
	 */
	public String getM_strAvailableActualEvents() {
		return m_strAvailableActualEvents;
	}
	/**
	 * @param availableActualEvents the m_strAvailableActualEvents to set
	 */
	public void setM_strAvailableActualEvents(String availableActualEvents) {
		m_strAvailableActualEvents = availableActualEvents;
	}
	/**
	 * @return the m_strAvailableBudgetEvents
	 */
	public String getM_strAvailableBudgetEvents() {
		return m_strAvailableBudgetEvents;
	}
	/**
	 * @param availableBudgetEvents the m_strAvailableBudgetEvents to set
	 */
	public void setM_strAvailableBudgetEvents(String availableBudgetEvents) {
		m_strAvailableBudgetEvents = availableBudgetEvents;
	}
	/**
	 * @return the m_datePhPayStartDate
	 */
	public Date getM_datePhPayStartDate() {
		return m_datePhPayStartDate;
	}
	/**
	 * @param phPayStartDate the m_datePhPayStartDate to set
	 */
	public void setM_datePhPayStartDate(Date phPayStartDate) {
		m_datePhPayStartDate = phPayStartDate;
	}
	/**
	 * @return the m_datePhPayEndDate
	 */
	public Date getM_datePhPayEndDate() {
		return m_datePhPayEndDate;
	}
	/**
	 * @param phPayEndDate the m_datePhPayEndDate to set
	 */
	public void setM_datePhPayEndDate(Date phPayEndDate) {
		m_datePhPayEndDate = phPayEndDate;
	}
	/**
	 * @return the m_strEventDate
	 */
	public String getM_strEventDate() {
		return m_strEventDate;
	}
	/**
	 * @param eventDate the m_strEventDate to set
	 */
	public void setM_strEventDate(String eventDate) {
		m_strEventDate = eventDate;
	}
	 
	public String getM_strAvailableMonthlyEventsForIPS() {
		return m_strAvailableMonthlyEventsForIPS;
	}
	public void setM_strAvailableMonthlyEventsForIPS(
			String availableMonthlyEventsForIPS) {
		m_strAvailableMonthlyEventsForIPS = availableMonthlyEventsForIPS;
	}
	public String getM_strAvailableIPSEventsForIPS() {
		return m_strAvailableIPSEventsForIPS;
	}
	public void setM_strAvailableIPSEventsForIPS(String availableIPSEventsForIPS) {
		m_strAvailableIPSEventsForIPS = availableIPSEventsForIPS;
	}
	public void setM_strAvailableIPSBudgetEvents(
			String m_strAvailableIPSBudgetEvents) {
		this.m_strAvailableIPSBudgetEvents = m_strAvailableIPSBudgetEvents;
	}
	public String getM_strAvailableIPSBudgetEvents() {
		return m_strAvailableIPSBudgetEvents;
	}

}

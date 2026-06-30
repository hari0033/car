/**
 * 
 */
package com.honda.cart2.web.eventprocessing;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.SessionScoped;
import javax.faces.component.UIOutput;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;

import org.apache.logging.log4j.LogManager; import org.apache.logging.log4j.Logger;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.context.RequestContext;
import org.primefaces.event.CellEditEvent;

import com.honda.cart2.common.dvo.AbstractDVO;
import com.honda.cart2.common.dvo.DropdownDVO;
import com.honda.cart2.common.dvo.HashMapDVO;
import com.honda.cart2.common.dvo.ListDVO;
import com.honda.cart2.common.dvo.PartLookupDVO;
import com.honda.cart2.common.dvo.RequestDVO;
import com.honda.cart2.common.dvo.ResponseDVO;
import com.honda.cart2.common.dvo.SupplierLookupDVO;
import com.honda.cart2.common.dvo.UserInfoDVO;
import com.honda.cart2.common.exception.ApplicationException;
import com.honda.cart2.common.util.ApplicationConstantsIF;
import com.honda.cart2.common.util.Utility;
import com.honda.cart2.common.web.AbstractBackingBean;
import com.honda.cart2.common.web.LookupBean;
import com.honda.cart2.dataaccess.eventcreation.EventDVO;
import com.honda.cart2.dataaccess.eventprocessing.EventPartCostDVO;
import com.honda.cart2.dataaccess.eventprocessing.EventPartCostFindDVO;
import com.honda.cart2.dataaccess.eventprocessing.EventPartDVO;
import com.honda.cart2.dataaccess.eventprocessing.EventProcessingSQLIF;
import com.honda.cart2.dataaccess.eventprocessing.EventProdVolDVO;
import com.honda.cart2.dataaccess.eventprocessing.EventProdVolFindDVO;
import com.honda.cart2.dataaccess.eventprocessing.ReviewEventCostChangesDVO;
import com.honda.cart2.dataaccess.report.ReportCostCmpResultDVO;
import com.honda.cart2.service.eventprocessing.EventProcessingService;
import com.honda.cart2.web.report.StckPart_ReportBackingBean;

/**
 * @author VCC89569
 *
 */

@ManagedBean(name="eventProcessingBackingBean")
@SessionScoped
public class EventProcessingBackingBean extends AbstractBackingBean{
	private static Logger logger = LogManager
	.getLogger(EventProcessingBackingBean.class);
	
	@ManagedProperty(value = "#{eventProcessingService}")
	//Service class injected
	EventProcessingService eventProcessingService;
	
	@ManagedProperty(value="#{lookupBean}") 
	LookupBean lookupBean;
	
	/*Filter Criteria*/
	private String m_strEventName;
	private String m_strDummyEventName;
	private String m_strItemEventCode;
	private String m_strEventRevision;
	private int m_intEventRevision;
	private BigDecimal m_bigEventRevision;
	
	private String m_strEventDesc;
	private String m_strEventParamName;
	private String m_strPartNo;
	private String m_strPartName;
	private String m_strProcGrp;
	private String m_strPartColor;
	private String m_strCostCategory;
	private String m_strPlantCode;
	private String m_strSupplierNumber;
	private String m_strSupplierName;
	private String m_strRptingCurrCode;
	private String m_strPmtCurrCode;
	private String m_strDesignSec;
	private String m_strCarryExc;
	private boolean m_boolNoApp;
	private boolean m_boolNoCost;
	private boolean m_boolNoInvest;
	private String m_strEventType;
	private String m_strProductType;
	
	//Review cost changes screen variables.
	private String m_strPartNoReview;
	private String m_strPartColorReview;
	private String m_strSupplierNoReview;
	private String m_strPlantLocReview;
	private String m_strBeDrwCostReview;
	private String m_strAdjBeDrwCostReview;
	private BigDecimal m_bAdjBeDrwCostReview;
	private String m_strAdjAmtReview;
	private String m_strAdjAmtCommentReview;
	
	//Review cost changes popup screen variables.
	private String m_strPartNoReviewDlg;
	private String m_strPartColorReviewDlg;
	private String m_strSupplierNoReviewDlg;
	private String m_strPlantLocReviewDlg;
	private Double m_dBeDrwCostReviewDlg;
	private Double m_dAdjBeDrwCostReviewDlg;
	private String m_strEventLoadDt;

	//Fields for popup Cost Change DataGrid
	private String m_strCostChangeCode;
	private String m_strCodeDesc;
	private BigDecimal m_bigCostChgAmt;
	private Date m_dtNewQtEffDt;
	private String m_strComment;
	private java.util.Date m_dtNewQuoteDate;
	private String m_strNewQuoteDt;
	BigDecimal costChangeUpdateValue = new BigDecimal(0);
	boolean costChangeFlag = false;
	
	/*Filter Drop downs*/
	private LinkedHashMap m_hmpEventName;
	private LinkedHashMap m_hmpEventNme;
	
	private String m_strEventNamePrdVol;
	private String m_strDummyEventNamePrdVol;
	private BigDecimal m_bigEventRevPrdVol;
	private LinkedHashMap m_hmpEventNamePrdVol; //event prod vol search screen 
	private LinkedHashMap m_hmpEvntNmePrdVolMap;//event prod vol search screen
	private LinkedHashMap m_hmpItemCostCodePrdVol;//event prod vol search screen
	private LinkedHashMap m_hmpPlantLocPrdVolMap;//event prod vol search screen
	private LinkedHashMap m_hmpPlantLocPrdVol;//event prod vol search screen
	private String m_strPlantLocPrdVol;//event prod vol search screen
	private String m_strEventNameValue;//event prod vol search screen
	private String m_strModelPrdVol;//event prod vol search screen
	private LinkedHashMap m_hmpModelPrdVolMap;//event prod vol search screen
	private LinkedHashMap m_hmpTypePrdVolMap;//event prod vol search screen
	private String m_strTypePrdVol;//event prod vol search screen
	private LinkedHashMap m_hmpOptionPrdVolMap;//event prod vol search screen
	private String m_strOptionPrdVol;//event prod vol search screen
	private String m_strPrdVolRadio;//event prod vol search screen
	private Integer m_nPrdVolMnthRadio;//event prod vol search screen
	private List<EventProdVolDVO> m_leventPrdVolList;//event prod vol search screen
	private EventProdVolDVO selectedEventPrdVol;
	private int rowKeyPrdVol;
	private boolean m_Mnth12;
	private boolean m_Mnth15;
	private String m_strModel;
	private String m_strType;
	private String m_strOption;
	private String m_strCatCode;
	private BigDecimal m_bigTotal;
	private BigDecimal m_bigJan;
	private BigDecimal m_bigFeb;
	private BigDecimal m_bigMar;
	private BigDecimal m_bigApr;
	private BigDecimal m_bigMay;
	private BigDecimal m_bigJun;
	private BigDecimal m_bigJul;
	private BigDecimal m_bigAug;
	private BigDecimal m_bigSep;
	private BigDecimal m_bigOct;
	private BigDecimal m_bigNov;
	private BigDecimal m_bigDec;
	private BigDecimal m_bigNjan;
	private BigDecimal m_bigNfeb;
	private BigDecimal m_bigNmar;
	
	
	private LinkedHashMap m_hmpEvntNme;
	private LinkedHashMap m_hmpItemCostCode;
	private LinkedHashMap m_hmpEventDetail;
	private LinkedHashMap m_hmpPlantCode;
	private LinkedHashMap m_hmpProcGrp;
	private LinkedHashMap m_hmpPaymentCurr;
	private LinkedHashMap m_hmpPaymentCurrR;
	private LinkedHashMap m_hmpPartColor;
	private LinkedHashMap m_hmpDesignSection;
	private LinkedHashMap m_hmpCarryExclusive;
	private LinkedHashMap m_hmpCostCategory;
	
	private boolean m_bEventProdApplyBtn = true;
	
	private HashMapDVO hashMapDVO;
	private HashMap hMap;
	private List<ReviewEventCostChangesDVO> m_lReviewEventCostChgList;
	private ReviewEventCostChangesDVO selectedReviewEventCostChanges;
	private List<EventPartCostDVO> m_leventPartCostList;
	private List<EventPartCostDVO> m_lSelectedEventPartCostList;	
	private EventPartCostDVO selectedEventPartCost;
	private EventPartCostDVO selectedReviewPartCost;
	
	private String m_strOkConfirmationMsg;
	private String action;
	private String m_strOkErrorMsg;
	private String m_strEffDateErrorMsg;

	/* Search List */
	private ArrayList<EventPartDVO> m_eventPartList;
	
	private boolean m_Sp506;
	private boolean m_Sp615;
	
	/* Selection */
	private EventPartDVO m_selectedPart;
	private boolean m_bGBBaseCost;
	private boolean m_bGBDrawingCost;
	private boolean m_bGBEntireEvt;
	private boolean m_bBCDataCheckOk;
	private boolean m_bApplyEnabled;
	private boolean m_bDetailsEnabled;
	private boolean m_bApplyVisibleFlag;

	private Map<String,EventProdVolDVO> m_hmpSelectedPrdVolDetails;
	private Map<String,ReviewEventCostChangesDVO> m_hmpSelectedReviewCostChangeDetails;
	private Map<String,EventPartCostDVO> m_hmpSelectedEventPartCostDetails;

	private boolean m_bEditableDatatable;
	private boolean m_bEnabledOkApplyBtn;
	private boolean m_bEditableFields;

	private String m_strParentPage;
	private String m_strPmtCurrCodeForSearch;
	
	private boolean fromCcdScrn;
	
	/**
	 * Added below variables as part of Project Id: PR03601 CART 2 Phase 2.
	 * Use case: 22 - Perform Cost Maintenance
	 */
	private String m_strPartLevel;
	private boolean m_bSupply;
	private LinkedHashMap m_hmpCostChangeCode;
	private LinkedHashMap m_hmpCostChangeCodeReason;
	private List<ReviewEventCostChangesDVO> m_lReviewEventPurCostChgList;
	private ReviewEventCostChangesDVO selectedReviewEventPurCostChanges;
	private boolean m_bIsJapanPart;
	private String m_strProcAdjmtAmt;
	private String m_strPurAdjmtAmt;
	private String m_strProcAdjustedAmt;
	private String m_strPurAdjustedAmt;
	private String m_strProcBaseCostInYen;
	private String m_strPurBaseCostInYen;
	private String m_strProcEndCostInYen;
	private String m_strPurEndCostInYen;
	private String m_strProcAdjmtAmtInYen;
	private String m_strPurAdjmtAmtInYen;
	private String m_strProcAdjustedAmtInYen;
	private String m_strPurAdjustedAmtInYen;
	private String m_strProcessTba;
	private String m_strPurchaseTba;
	private String m_strProcTbaInYen;
	private String m_strPurTbaInYen;
	private String m_strPartQuoteProcessInYen;
	private String m_strPartQuotePurInYen;
	private String m_strProcessEndCost;
	private String m_strPurchaseEndCost; 
	private String m_strCostChngConfirmMsg;
	private List<ReviewEventCostChangesDVO> m_lReviewEventCostChgListOrig;
	private List<ReviewEventCostChangesDVO> m_lReviewEventPurCostChgListOrig;  
	private List<ReviewEventCostChangesDVO> m_lReviewEventPurCostChgListNew;
	private String m_strValidateActualAttachedToBudgetMessage;
	private String m_strQuoteNo;
	private String m_strQuoteComment;
	private boolean purchaseChangesModified;
	private boolean processChangesModified;
	private List<SelectItem> codes;
	private List<SelectItem> codeReasons;
	private final String defaultCost = "0.0000"; 
	private String costChngAmtJpy;
	private boolean m_Sp617;
	private String m_strE2AdjmtAmt;
	private String m_strE2AdjustedAmt;
	private String m_strE2AdjmtAmtInYen;
	private String m_strE2AdjustedAmtInYen;
	private String m_strNewE2CostInYen;
	private String m_strMonthlyEndCostInYen;
	private String m_strE2Tba;
	private String m_strE2TbaInYen;
	private String m_strCostColHeader = "Base Cost";
	private boolean m_bDisableLevelSupply;
	private String m_strMonthlyEndCost;
	private String m_strBaseCost;
	private String m_strBaseCostInYen;
	private String m_strPartQuoteProcess;
	private BigDecimal exRate = new BigDecimal(1);
	private BigDecimal fobRate = new BigDecimal(1);
	private String m_strPurchaseBaseCost;
	private String m_strPurchaseBaseCostInYen;
	private String m_strNewProcessCost;
	private String m_strNewPurchaseCost;
	private String m_strPartQuotePurchase;
	private final BigDecimal defaultDeciValue = new BigDecimal(0);
	private boolean isOldEvent = false;
	private String m_strOnChangeOf;
	private String m_strProcBaseCostComments;
	

	/**
	 * 
	 */
	public EventProcessingBackingBean() {
		logger.debug("\nInside EventProcessingBackingBean");
		if(!FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"maintainEventPart.xhtml") &&  
				!FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"reportStackedPartList.xhtml")){
			clearManagedBeansFromSession("eventProcessingBackingBean");
			if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"maintaineventcost.xhtml"))
				getFilterValues();
		}
	}

	public void onPageload(){
		String viewId = FacesContext.getCurrentInstance().getViewRoot().getViewId();
		if(viewId.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"maintaineventcost.xhtml")
				&& null != m_strParentPage && m_strParentPage.equalsIgnoreCase("maintainEventPart")){
			m_strParentPage = null;
			clearManagedBeansFromSession("");
			init();
		}
		
		if(viewId.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"maintaineventcost.xhtml"))
			getSecurityAccess("MaintainEventCostFormId");
	}
	
	private void getFilterValues() {
		HashMap<String, String> sessionFilterMap = getFilterMapFromSession(ApplicationConstantsIF.SESSIONKEY.SESSION_FILTER_PARAM_EVENT_PROCESSING);
		
		m_strDummyEventName = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_REV_DISPLAY_NAME));
		m_strEventName = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_NAME));
		m_bigEventRevision = (null == sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_REV) ? new BigDecimal(0) 
								: new BigDecimal((String)sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_REV)));
		
		m_strItemEventCode = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_TYPE));
		m_strEventDesc = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_DESC));
		m_strPartNo = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.PART_NUM));
		m_strSupplierNumber = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.SUPPLIER_NUM));
		m_strPmtCurrCodeForSearch = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.PMT_CURRENCY));
		m_strDesignSec = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.DESIGN_SECTION));
		m_strProcGrp = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.PROC_GROUP));
		m_strCarryExc = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.CARRY_EXCLUSIVE));
		
		m_bDisableLevelSupply = true;
		if(Utility.isStringNullOrEmpty(m_strItemEventCode) || "MPCE".equalsIgnoreCase(m_strItemEventCode) || "NMCE".equalsIgnoreCase(m_strItemEventCode))
			m_bDisableLevelSupply = false;
	}
	
	/**
	 * @param filterValueMap
	 * @param eventPartCostFindDVO
	 */
	private void setFilterValues(HashMap<String, String> filterValueMap,
			EventPartCostFindDVO eventPartCostFindDVO) {
	
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_REV_DISPLAY_NAME, m_strDummyEventName);
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_NAME, eventPartCostFindDVO.getM_strEventName());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_REV, String.valueOf(eventPartCostFindDVO.getM_bigEventRev()));
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_TYPE, eventPartCostFindDVO.getM_strCmsItemCode());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_DESC, eventPartCostFindDVO.getM_strEventDesc());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.PART_NUM, eventPartCostFindDVO.getM_strPartNo());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.SUPPLIER_NUM, eventPartCostFindDVO.getM_SupplierNumber());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.PMT_CURRENCY, eventPartCostFindDVO.getM_strPaymentCurrency());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.DESIGN_SECTION, eventPartCostFindDVO.getM_strDesignSect());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.PROC_GROUP, eventPartCostFindDVO.getM_strProcGroup());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.CARRY_EXCLUSIVE, eventPartCostFindDVO.getM_strCarryExclusive());
	}

	
	@PostConstruct
	public void init() {

	if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"maintaineventcost.xhtml"))
		eventPartSearchInit();
		
		m_strPmtCurrCode = ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_CURRENCY;
		m_strPmtCurrCodeForSearch = ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_CURRENCY;
	if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"eventprodvolume.xhtml")){
		populateRadioBtn();
		populateEventNameProdVolDropDown(); //event prd vol search
		populateEventProdVolDropdowns(true, true, true, true);
	}
		m_bApplyVisibleFlag = true;
		m_bApplyEnabled = true;
		m_bDetailsEnabled = true;
		
		onSupplierNoChange();
		RequestContext.getCurrentInstance().update("formFocusID");
		
	}
	
	private void populateRadioBtn(){
		m_strPrdVolRadio = "B";
		m_nPrdVolMnthRadio = 12;
	}
	
	public void changeApplyBtn(){
		m_bApplyEnabled = true;
	}
	
	
	public void getEventCostDetails(boolean isRedirect){
		
			try {
				
				DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);	
			if(null==m_leventPartCostList || m_leventPartCostList.size()==0 || null==selectedEventPartCost){
				addMessage(FacesMessage.SEVERITY_WARN, "Please select a record." , null, null);
				RequestContext.getCurrentInstance().update("MaintainEventCostFormId:messages");
			}else{
				populateEventPartCostDropDown();
				
				m_lReviewEventCostChgListOrig = new ArrayList<ReviewEventCostChangesDVO>();
				m_lReviewEventPurCostChgListOrig = new ArrayList<ReviewEventCostChangesDVO>();
				m_lReviewEventPurCostChgListNew = new ArrayList<ReviewEventCostChangesDVO>();
				
				selectedReviewPartCost = selectedEventPartCost;
				
				getExchangeRates(selectedReviewPartCost);
				selectedEventPartCost.setM_bigExRate(exRate);
				selectedEventPartCost.setM_bigFobRate(fobRate);
				
				selectedReviewPartCost.setM_bigExRate(exRate);
				selectedReviewPartCost.setM_bigFobRate(fobRate);
				
				m_strPartNoReview = selectedReviewPartCost.getM_strPartNo();
				m_strPartColorReview = selectedReviewPartCost.getM_strPartColor();
				m_strSupplierNoReview = selectedReviewPartCost.getM_nSupplierNumber();
				m_strPlantLocReview = selectedReviewPartCost.getM_strPlantLoc();
				m_strBeDrwCostReview = selectedReviewPartCost.getM_strBaseCost();
				m_strPmtCurrCode = selectedReviewPartCost.getM_strRptCurr();
				m_strProcBaseCostComments=selectedReviewPartCost.getM_strProcBaseCostComments();
	
				String rpt = selectedReviewPartCost.getM_strRptCurr();
				selectedReviewPartCost.setM_strPmtCurrency(rpt);
				
				m_strAdjBeDrwCostReview = selectedReviewPartCost.getM_strBaseCost();
				
				String cmsCode = selectedReviewPartCost.getM_strItemEventCode();
				
				m_bIsJapanPart = false;
				if("MPCE".equals(cmsCode) || "NMCE".equals(cmsCode)){
					
					if(!Utility.isStringNullOrEmpty(m_strSupplierNoReview) && m_strSupplierNoReview.contains("JN")){
						m_bIsJapanPart = true;
					}
				ResponseDVO responseDVO = populateAdjAmtLoadDate(selectedReviewPartCost);
				
				if(responseDVO != null) {
					EventPartCostDVO adjAmtLdDtDVO = (EventPartCostDVO) responseDVO.getM_abstractDVO();
					m_strAdjAmtReview = Utility.isStringNullOrEmpty(adjAmtLdDtDVO.getM_strAdjAmtReview()) || adjAmtLdDtDVO.getM_strAdjAmtReview().equals("0") ? "" : adjAmtLdDtDVO.getM_strAdjAmtReview();
					m_strAdjAmtCommentReview = null != adjAmtLdDtDVO.getM_strAcCommentText()? adjAmtLdDtDVO.getM_strAcCommentText() : "";
					m_strEventLoadDt = null != adjAmtLdDtDVO.getM_strEventLoadDate()? adjAmtLdDtDVO.getM_strEventLoadDate() : "";
					m_strProcAdjmtAmtInYen = Utility.isStringNullOrEmpty(adjAmtLdDtDVO.getM_strAdjAmtReviewInYen()) || "0".equals(adjAmtLdDtDVO.getM_strAdjAmtReviewInYen()) ? "" : adjAmtLdDtDVO.getM_strAdjAmtReviewInYen();
					
					m_strBaseCost = adjAmtLdDtDVO.getM_strBaseCost();
					m_strPurchaseBaseCost = adjAmtLdDtDVO.getM_strPurchaseBaseCost();
					m_strPartQuoteProcess = adjAmtLdDtDVO.getM_strPartQuoteProcess();
					m_strPartQuotePurchase = adjAmtLdDtDVO.getM_strPartQuotePurchase();
					m_strProcessEndCost = adjAmtLdDtDVO.getM_strNewCost();
					m_strPurchaseEndCost = adjAmtLdDtDVO.getM_strPurchaseEndCost();
					
					
					//TODO get purchase adjustment amount in USD and Yen and process adjustment amount in Yen
					//m_strPurAdjmtAmt =
					//m_strPurAdjmtAmtInYen = 
					
					selectedReviewPartCost.setM_strProcessBaseCostInYen(df.format(new Double(adjAmtLdDtDVO.getM_strProcessBaseCostInYen())));
					m_strBaseCostInYen = selectedReviewPartCost.getM_strProcessBaseCostInYen();
					selectedReviewPartCost.setM_strPurchaseBaseCostInYen(df.format(new Double(adjAmtLdDtDVO.getM_strPurchaseBaseCostInYen())));
					m_strPurchaseBaseCostInYen = df.format(new Double(adjAmtLdDtDVO.getM_strPurchaseBaseCostInYen()));
					
					if("".equals(m_strProcAdjmtAmtInYen))
						m_strProcEndCostInYen = df.format(new Double(adjAmtLdDtDVO.getM_strProcessEndCostInYen()));
					else {
						Double adjmtAmount = m_strProcAdjmtAmtInYen!=null ? new Double(m_strProcAdjmtAmtInYen) : 0;
						m_strProcEndCostInYen = df.format(new Double(adjAmtLdDtDVO.getM_strProcessEndCostInYen()) + adjmtAmount);
					}
					selectedReviewPartCost.setM_strProcessEndCostInYen(m_strProcEndCostInYen);
					
					m_strPurEndCostInYen = df.format(new Double(adjAmtLdDtDVO.getM_strPurchaseEndCostInYen()));
					selectedReviewPartCost.setM_strPurchaseEndCostInYen(m_strPurEndCostInYen);
					
					m_strPartQuoteProcessInYen = df.format(new Double(adjAmtLdDtDVO.getM_strPartQuoteProcessInYen()));
					selectedReviewPartCost.setM_strPartQuoteProcessInYen(m_strPartQuoteProcessInYen);
					
					m_strPartQuotePurInYen = df.format(new Double(adjAmtLdDtDVO.getM_strPartQuotePurchaseInYen()));
					selectedReviewPartCost.setM_strPartQuotePurchaseInYen(m_strPartQuotePurInYen);
					
				}
				
				m_strProcAdjustedAmt = df.format(new BigDecimal(!Utility.isStringNullOrEmpty(m_strBaseCost)?m_strBaseCost:"0").add(new BigDecimal(Utility.isStringNullOrEmpty(m_strAdjAmtReview)?"0":m_strAdjAmtReview)));
				m_strProcAdjustedAmtInYen = df.format(new BigDecimal(!Utility.isStringNullOrEmpty(m_strBaseCostInYen)?m_strBaseCostInYen:"0").add(new BigDecimal(Utility.isStringNullOrEmpty(m_strProcAdjmtAmtInYen)?"0":m_strProcAdjmtAmtInYen)));
				
				m_strPurAdjustedAmt = df.format(new BigDecimal(!Utility.isStringNullOrEmpty(selectedReviewPartCost.getM_strPurchaseBaseCost())?selectedReviewPartCost.getM_strPurchaseBaseCost():"0").add(new BigDecimal(Utility.isStringNullOrEmpty(m_strPurAdjmtAmt)?"0":m_strPurAdjmtAmt)));
				m_strPurAdjustedAmtInYen = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(new BigDecimal(!Utility.isStringNullOrEmpty(selectedReviewPartCost.getM_strPurchaseBaseCostInYen())?selectedReviewPartCost.getM_strPurchaseBaseCostInYen():"0").add(new BigDecimal(Utility.isStringNullOrEmpty(m_strPurAdjmtAmtInYen)?"0":m_strPurAdjmtAmtInYen)));
				
				populateCostChangesGrid(selectedReviewPartCost);
				populateCostChangeDD();
				
				BigDecimal currMnthCostChngInYen = new BigDecimal(0.0000);
				if(null != m_lReviewEventCostChgList){
					BigDecimal b_adjBegDrwCst = new BigDecimal(m_strProcAdjustedAmt);
					costChangeUpdateValue = new BigDecimal(0);
					for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
						//Uncomment Above line and remove below if-else code when USD-JPY changes are reverted back
						if(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")){
							costChangeUpdateValue = costChangeUpdateValue.add(costChangesDVO.getM_bigCostChangeAmt() != null ?costChangesDVO.getM_bigCostChangeAmt().multiply(fobRate).divide(exRate, 4, RoundingMode.DOWN)  : new BigDecimal(0.0000));
						}else{
							costChangeUpdateValue = costChangeUpdateValue.add(costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
						}
							currMnthCostChngInYen = currMnthCostChngInYen.add(costChangesDVO.getM_bigCostChangeAmtInYen() != null ? costChangesDVO.getM_bigCostChangeAmtInYen() : new BigDecimal(0.0000));

	
					}
					selectedReviewPartCost.setM_strNewProcessCost((costChangeUpdateValue.add(b_adjBegDrwCst).toString()));
					m_strNewProcessCost = df.format(costChangeUpdateValue.add(b_adjBegDrwCst));
				}
				selectedReviewPartCost.setM_strCurrMnthCstChngInYen(df.format(currMnthCostChngInYen));
				
				if(null != m_lReviewEventPurCostChgList){
					BigDecimal b_calcCostChange = new BigDecimal(0);
					BigDecimal b_adjBegDrwCst = new BigDecimal(m_strPurAdjustedAmt);
					for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventPurCostChgList){
						
							b_calcCostChange = b_calcCostChange.add(costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
						
					}
					selectedReviewPartCost.setM_strNewPurchaseBaseCost(b_calcCostChange.add(b_adjBegDrwCst).toString());//PCCs + Adjusted BC
					m_strNewPurchaseCost = df.format(b_calcCostChange.add(b_adjBegDrwCst));
				}
				
				
				BigDecimal pqpc = !Utility.isStringNullOrEmpty(m_strPartQuoteProcess) ? new BigDecimal(m_strPartQuoteProcess) : defaultDeciValue;
				m_strProcessTba = df.format(!Utility.isStringNullOrEmpty(m_strNewProcessCost) ? new BigDecimal(m_strNewProcessCost).subtract(pqpc) : defaultDeciValue.subtract(pqpc));
				
				
				BigDecimal pqpcInYen = !Utility.isStringNullOrEmpty(m_strPartQuoteProcessInYen) ? new BigDecimal(m_strPartQuoteProcessInYen) : defaultDeciValue;
				m_strProcTbaInYen = df.format(!Utility.isStringNullOrEmpty(m_strProcEndCostInYen) ? new BigDecimal(m_strProcEndCostInYen).subtract(pqpcInYen) : defaultDeciValue.subtract(pqpcInYen));
				
				
				BigDecimal purPqpc = !Utility.isStringNullOrEmpty(m_strPartQuotePurchase) ? new BigDecimal(m_strPartQuotePurchase) : defaultDeciValue;
				m_strPurchaseTba = df.format(!Utility.isStringNullOrEmpty(m_strNewPurchaseCost) ? new BigDecimal(m_strNewPurchaseCost).subtract(purPqpc) : defaultDeciValue.subtract(purPqpc));
				
				

				BigDecimal purPqpcInYen = !Utility.isStringNullOrEmpty(m_strPartQuotePurInYen) ? new BigDecimal(m_strPartQuotePurInYen) : defaultDeciValue;
				m_strPurTbaInYen = df.format(!Utility.isStringNullOrEmpty(m_strPurEndCostInYen) ? new BigDecimal(m_strPurEndCostInYen).subtract(purPqpcInYen) : defaultDeciValue.subtract(purPqpcInYen));
				
				
			}
			else if("E2CE".equals(cmsCode)){
				if(!Utility.isStringNullOrEmpty(m_strSupplierNoReview) && m_strSupplierNoReview.contains("JN")){
					m_bIsJapanPart = true;
				}
				
				m_strMonthlyEndCost = selectedReviewPartCost.getM_strMonthlyEndCost();
				m_strBaseCost = selectedReviewPartCost.getM_strE2Cost();
				
				ResponseDVO responseDVO = populateAdjAmtLoadDate(selectedReviewPartCost);
				if(responseDVO != null) {
					EventPartCostDVO adjAmtLdDtDVO = (EventPartCostDVO) responseDVO.getM_abstractDVO();
					m_strE2AdjmtAmt = Utility.isStringNullOrEmpty(adjAmtLdDtDVO.getM_strAdjAmtReview()) || adjAmtLdDtDVO.getM_strAdjAmtReview().equals("0") ? "" : adjAmtLdDtDVO.getM_strAdjAmtReview();
					m_strEventLoadDt = null != adjAmtLdDtDVO.getM_strEventLoadDate()? adjAmtLdDtDVO.getM_strEventLoadDate() : "";
					m_strE2AdjmtAmtInYen = Utility.isStringNullOrEmpty(adjAmtLdDtDVO.getM_strAdjAmtReviewInYen()) || "0".equals(adjAmtLdDtDVO.getM_strAdjAmtReviewInYen()) ? "" : adjAmtLdDtDVO.getM_strAdjAmtReviewInYen();
					
					selectedReviewPartCost.setM_strE2CostInYen(df.format(new Double(adjAmtLdDtDVO.getM_strE2CostInYen())));
					
					m_strBaseCostInYen = selectedReviewPartCost.getM_strE2CostInYen();
					m_strMonthlyEndCostInYen = df.format(new Double(adjAmtLdDtDVO.getM_strMonthlyEndCostInYen()));
					selectedReviewPartCost.setM_strMonthlyEndCostInYen(m_strMonthlyEndCostInYen);
				}
				
				populateCostChangesGridE2ce(selectedReviewPartCost);
				populateCostChangeDD();
				
				m_strE2AdjustedAmt = df.format(new BigDecimal(!Utility.isStringNullOrEmpty(m_strBaseCost)?m_strBaseCost:"0").add(new BigDecimal(Utility.isStringNullOrEmpty(m_strE2AdjmtAmt)?"0":m_strE2AdjmtAmt)));
				m_strE2AdjustedAmtInYen = df.format(new BigDecimal(!Utility.isStringNullOrEmpty(m_strBaseCostInYen)?m_strBaseCostInYen:"0").add(new BigDecimal(Utility.isStringNullOrEmpty(m_strE2AdjmtAmtInYen)?"0":m_strE2AdjmtAmtInYen)));
				
				BigDecimal b_adjBegDrwCst = new BigDecimal(m_strE2AdjustedAmt);
				BigDecimal b_adjBegDrwCstInYen = new BigDecimal(m_strE2AdjustedAmtInYen);
				BigDecimal currMnthCostChng = new BigDecimal(0.0000);
				BigDecimal currMnthCostChngInYen = new BigDecimal(0.0000);
				if(null != m_lReviewEventCostChgList){
					for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){

							currMnthCostChng = currMnthCostChng.add(costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
							currMnthCostChngInYen = currMnthCostChngInYen.add(costChangesDVO.getM_bigCostChangeAmtInYen() != null ? costChangesDVO.getM_bigCostChangeAmtInYen() : new BigDecimal(0.0000));

					}
				}
				selectedReviewPartCost.setM_strNewE2Cost(currMnthCostChng.add(b_adjBegDrwCst).toString());
				m_strNewE2CostInYen = currMnthCostChngInYen.add(b_adjBegDrwCstInYen).toString();
				selectedReviewPartCost.setM_strNewE2CostInYen(m_strNewE2CostInYen);

				BigDecimal newE2Cost = !Utility.isStringNullOrEmpty(selectedReviewPartCost.getM_strNewE2Cost()) ? new BigDecimal(selectedReviewPartCost.getM_strNewE2Cost()) : defaultDeciValue;
				BigDecimal b_tba = newE2Cost.subtract(!Utility.isStringNullOrEmpty(m_strMonthlyEndCost) ? new BigDecimal(m_strMonthlyEndCost) : new BigDecimal(0));
				m_strE2Tba = df.format(b_tba);

				BigDecimal newE2CostInYen = !Utility.isStringNullOrEmpty(selectedReviewPartCost.getM_strNewE2CostInYen()) ? new BigDecimal(selectedReviewPartCost.getM_strNewE2CostInYen()) : defaultDeciValue;
				BigDecimal b_tba_in_yen = newE2CostInYen.subtract(!Utility.isStringNullOrEmpty(m_strMonthlyEndCostInYen) ? new BigDecimal(m_strMonthlyEndCostInYen) : new BigDecimal(0));
				m_strE2TbaInYen = b_tba_in_yen.toString();
			}
				
			if(isRedirect){
	
				checkEventFreezeConditions();
				if("E2CE".equals(cmsCode) || "MPCE".equals(cmsCode) || "NMCE".equals(cmsCode)){
					if(!m_bEditableFields){
						for(ReviewEventCostChangesDVO reviewEventCostChangesDVO : m_lReviewEventCostChgList){
							reviewEventCostChangesDVO.setM_bIsProcCodeEditable(false);
							reviewEventCostChangesDVO.setM_bIsProcReasonEditable(false);
							reviewEventCostChangesDVO.setM_bIsProcEffDateEditable(false);
							reviewEventCostChangesDVO.setM_bIsProcCommentsEditable(false);
							reviewEventCostChangesDVO.setM_bIsAmtEditable(false);
							reviewEventCostChangesDVO.setM_bShowComments(true);
						}
					}
				}
				m_hmpSelectedReviewCostChangeDetails = new HashMap<String,ReviewEventCostChangesDVO>();
				FacesContext.getCurrentInstance().getExternalContext().redirect("maintainEventPartCostWrapper.xhtml");
			}
				m_hmpSelectedReviewCostChangeDetails = new HashMap<String,ReviewEventCostChangesDVO>();
			}
		} catch (ApplicationException e) {
			handleApplicationException(e, null);
		}
		catch (Exception e) {
			handleSystemException(e, null);
		}
	}

	public void populateEventPartCostDropDown(){
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		AbstractDVO abstractDVO = new AbstractDVO();
		List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
		LinkedHashMap<Object , Object> allDetailMap = new LinkedHashMap<Object, Object>();
		
		DropdownDVO obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.PLANT_CODE_DROPDOWN,
				  EventProcessingSQLIF.HAM_PLANT_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN,null);
		inList.add(obj);
		

		
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.CURRENCYR_DROPDOWN,
				  EventProcessingSQLIF.PAYMENTR_CURR_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN,null);
		inList.add(obj);
		
		abstractDVO.setObject(inList);
		requestDVO.setM_abstractDVO(abstractDVO);
		try{
			responseDVO = eventProcessingService.populateDropdown(requestDVO);
			LinkedHashMap<String,LinkedHashMap<Object,Object>> outMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
			m_hmpPlantCode = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.PLANT_CODE_DROPDOWN);
			m_hmpPaymentCurrR = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.CURRENCYR_DROPDOWN);
		} catch(ApplicationException appExce){
			handleApplicationException(appExce);
		}
	}
	
	public String openEventPartCostFromCcdScreen(ReportCostCmpResultDVO selectedReportCostCmpDVO,String eventName) throws ApplicationException{
		
		eventPartSearchInit();
		
		m_strDummyEventName = eventName;
		m_strEventName = (String)((HashMap)m_hmpEventDetail.get(m_strDummyEventName)).get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_NAME_COLUMN);
		m_strItemEventCode = (String)((HashMap)m_hmpEventDetail.get(m_strDummyEventName)).get(ApplicationConstantsIF.APP_CONSTANTS.PH_CMS_ITEM_CODE_COLUMN);
		m_bigEventRevision = (BigDecimal)((HashMap)m_hmpEventDetail.get(m_strDummyEventName)).get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_REV_NO_COLUMN);
		m_strEventDesc = (String)((HashMap)m_hmpEventDetail.get(m_strDummyEventName)).get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_TEXT_COLUMN);
		m_strPartNo = selectedReportCostCmpDVO.getM_strCurrPartNo();		
		m_strSupplierNumber = selectedReportCostCmpDVO.getM_strCurrSupplier(); 
		m_strPlantCode = selectedReportCostCmpDVO.getM_strCurrPlant(); 
		//Uncomment Above 2 lines and remove below 2 lines when USD-JPY changes are reverted back
		m_strPmtCurrCode = !Utility.isStringNullOrEmpty(m_strSupplierNumber)&&m_strSupplierNumber.contains("JN")?"JPY":ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_CURRENCY;
		m_strPmtCurrCodeForSearch = !Utility.isStringNullOrEmpty(m_strSupplierNumber)&&m_strSupplierNumber.contains("JN")?"JPY":ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_CURRENCY;
		
		onSupplierNoChange();
		findNow();   //UC_51 show&tell suggestion
		return "maintaineventcost?faces-redirect=true";
	}
	
	public String returnToCcdScreen(){
		clearManagedBeansFromSession("stckPart_ReportBackingBean");
		StckPart_ReportBackingBean reportBean = (StckPart_ReportBackingBean) getSessionObject("stckPart_ReportBackingBean");
		reportBean.findNow();
		reportBean.setActiveIndex(2);
		return "reportStackedPartList?faces-redirect=true";
	}
	
	/*
	 * Fetch load date and adj amt
	 */
			
	public ResponseDVO populateAdjAmtLoadDate(EventPartCostDVO eventPartCostDVO){
		logger.debug("\n Entering EventProcessingBackingBean.populateCoshChangesGrid");
		RequestDVO requestDVO = instantiateRequestDVO();
		ResponseDVO responseDVO = null;
		eventPartCostDVO.setM_strEventName(m_strEventName);
		eventPartCostDVO.setM_bigEventRev(m_bigEventRevision);
		requestDVO.setM_abstractDVO(eventPartCostDVO);
		try{
			responseDVO = eventProcessingService.getAdjAmtLoadDt(requestDVO);
			}catch(ApplicationException applicationException){
				handleApplicationException(applicationException);
		}
			return responseDVO;
	}
	
	
	/**Method call to populate the Cost changes datagrid in the popup in review cost changes page
	 * Modified this method as part of Project Id: PR03601 CART 2 Phase 2.
	 * 
	 */
	public void populateCostChangesGrid(EventPartCostDVO eventPartCostDVO){
		logger.debug("\n Entering EventProcessingBackingBean.populateCoshChangesGrid");
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		eventPartCostDVO.setM_strEventName(m_strEventName);
		eventPartCostDVO.setM_bigEventRev(m_bigEventRevision);
		eventPartCostDVO.setM_strFromCurrency("USD");
		eventPartCostDVO.setM_strToCurrency("JPY");
		requestDVO.setM_abstractDVO(eventPartCostDVO);
		try{
			//Retrieves Process Cost Changes details
			responseDVO = eventProcessingService.getCostChangesGrid(requestDVO);
			ListDVO listDVO = (ListDVO)responseDVO.getM_abstractDVO();

			m_lReviewEventCostChgListOrig = (List<ReviewEventCostChangesDVO>)listDVO.getList();
			m_lReviewEventCostChgList = new ArrayList<ReviewEventCostChangesDVO>(m_lReviewEventCostChgListOrig);
			
			if(null != m_lReviewEventCostChgList && m_lReviewEventCostChgList.size() > 0){
				selectedReviewEventCostChanges = m_lReviewEventCostChgList.get(0);
			}
			
			//Retrieves Purchase Cost Changes details
			responseDVO = eventProcessingService.getPurchaseCostChangesGrid(requestDVO);
			listDVO = (ListDVO)responseDVO.getM_abstractDVO();
			
			m_lReviewEventPurCostChgListOrig = (List<ReviewEventCostChangesDVO>)listDVO.getList();
			m_lReviewEventPurCostChgList = new ArrayList<ReviewEventCostChangesDVO>(m_lReviewEventPurCostChgListOrig);
			
			if(null != m_lReviewEventPurCostChgList && m_lReviewEventPurCostChgList.size() > 0){
				selectedReviewEventPurCostChanges = m_lReviewEventPurCostChgList.get(0);
			}
		}catch(ApplicationException applicationException){
				handleApplicationException(applicationException);
		}catch (Exception ex) {
			handleSystemException(ex, null);
		}
			
		logger.debug("\n Exiting EventProcessingBackingBean.populateCostChangesGrid");
	}
	
	
	/**
	 * This method populates the Cost changes datagrid in review cost changes page for E2CE events
	 * Added this method as part of Project Id: PR03601 CART 2 Phase 2.
	 */
	public void populateCostChangesGridE2ce(EventPartCostDVO eventPartCostDVO){
		logger.debug("\n Entering EventProcessingBackingBean.populateCostChangesGridE2ce");
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		eventPartCostDVO.setM_strEventName(m_strEventName);
		eventPartCostDVO.setM_bigEventRev(m_bigEventRevision);
		eventPartCostDVO.setM_strFromCurrency("USD");
		eventPartCostDVO.setM_strToCurrency("JPY");
		requestDVO.setM_abstractDVO(eventPartCostDVO);
		try{
			//Retrieves Process Cost Changes details
			responseDVO = eventProcessingService.getCostChangesGrid(requestDVO);
			ListDVO listDVO = (ListDVO)responseDVO.getM_abstractDVO();
			m_lReviewEventCostChgListOrig = (List<ReviewEventCostChangesDVO>)listDVO.getList();
			m_lReviewEventCostChgList = new ArrayList<ReviewEventCostChangesDVO>(m_lReviewEventCostChgListOrig);
			
			if(null != m_lReviewEventCostChgList && m_lReviewEventCostChgList.size() > 0){
				selectedReviewEventCostChanges = m_lReviewEventCostChgList.get(0);
			}
		}catch(ApplicationException applicationException){
				handleApplicationException(applicationException);
		}catch (Exception ex) {
			handleSystemException(ex, null);
		}
		logger.debug("\n Exiting EventProcessingBackingBean.populateCostChangesGridE2ce");
	}
	
	

	
	/*
	 * This method is called when user selects a row in popup datagrid   
	 */
	public void getReviewEventCostDetails(){
		logger.debug("\n Entering getReviewEventCostDetails method ");
		
		String rpt = selectedReviewPartCost.getM_strRptCurr();
		selectedReviewPartCost.setM_strPmtCurrency(rpt);
		m_strPmtCurrCode = rpt;
		
		selectedEventPartCost = selectedReviewPartCost;
		
		m_strPartNoReview = selectedReviewPartCost.getM_strPartNo();
		m_strPartColorReview = selectedReviewPartCost.getM_strPartColor();
		m_strSupplierNoReview = selectedReviewPartCost.getM_nSupplierNumber();
		m_strPlantLocReview = selectedReviewPartCost.getM_strPlantLoc();
		
		m_strBeDrwCostReview = selectedReviewPartCost.getM_strBaseCost();
		m_strProcBaseCostComments=selectedReviewPartCost.getM_strProcBaseCostComments();
		
		String cmsCode = selectedReviewPartCost.getM_strItemEventCode();
		m_bIsJapanPart = false;
		
		selectedReviewPartCost.setM_bigExRate(exRate);
		selectedReviewPartCost.setM_bigFobRate(fobRate);
		
		if(cmsCode.equals("MPCE") || cmsCode.equals("NMCE")){
			
			if(!Utility.isStringNullOrEmpty(m_strSupplierNoReview) && m_strSupplierNoReview.contains("JN")){
				m_bIsJapanPart = true;
			}
			
			ResponseDVO responseDVO = populateAdjAmtLoadDate(selectedReviewPartCost);
			DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);
			
			if(responseDVO != null){
				EventPartCostDVO adjAmtLdDtDVO = (EventPartCostDVO) responseDVO.getM_abstractDVO();
				m_strAdjAmtReview = Utility.isStringNullOrEmpty(adjAmtLdDtDVO.getM_strAdjAmtReview()) || adjAmtLdDtDVO.getM_strAdjAmtReview().equals("0") ? "" : adjAmtLdDtDVO.getM_strAdjAmtReview();
				
				m_strAdjAmtCommentReview = null != adjAmtLdDtDVO.getM_strAcCommentText()? adjAmtLdDtDVO.getM_strAcCommentText() : "";
				m_strEventLoadDt = null != adjAmtLdDtDVO.getM_strEventLoadDate()? adjAmtLdDtDVO.getM_strEventLoadDate() : "";
				m_strAdjBeDrwCostReview = selectedReviewPartCost.getM_strNewCost();
				m_strAdjBeDrwCostReview = df.format(new BigDecimal(!Utility.isStringNullOrEmpty(m_strBeDrwCostReview)?m_strBeDrwCostReview:"0").add(new BigDecimal(!Utility.isStringNullOrEmpty(m_strAdjAmtReview)?m_strAdjAmtReview:"0")));
				m_strProcAdjmtAmtInYen = Utility.isStringNullOrEmpty(adjAmtLdDtDVO.getM_strAdjAmtReviewInYen()) || "0".equals(adjAmtLdDtDVO.getM_strAdjAmtReviewInYen()) ? "" : adjAmtLdDtDVO.getM_strAdjAmtReviewInYen();
				
				m_strBaseCost = adjAmtLdDtDVO.getM_strBaseCost();
				m_strPurchaseBaseCost = adjAmtLdDtDVO.getM_strPurchaseBaseCost();
				m_strPartQuoteProcess = adjAmtLdDtDVO.getM_strPartQuoteProcess();
				m_strPartQuotePurchase = adjAmtLdDtDVO.getM_strPartQuotePurchase();
				m_strProcessEndCost = adjAmtLdDtDVO.getM_strNewCost();
				m_strPurchaseEndCost = adjAmtLdDtDVO.getM_strPurchaseEndCost();
				
				//TODO get purchase adjustment amount in USD and Yen and process adjustment amount in Yen
				//m_strProcAdjmtAmtInYen =
				//m_strPurAdjmtAmt =
				//m_strPurAdjmtAmtInYen = 
				
				selectedReviewPartCost.setM_strProcessBaseCostInYen(df.format(new Double(adjAmtLdDtDVO.getM_strProcessBaseCostInYen())));
				m_strBaseCostInYen = selectedReviewPartCost.getM_strProcessBaseCostInYen();
				selectedReviewPartCost.setM_strPurchaseBaseCostInYen(df.format(new Double(adjAmtLdDtDVO.getM_strPurchaseBaseCostInYen())));
				m_strPurchaseBaseCostInYen = df.format(new Double(adjAmtLdDtDVO.getM_strPurchaseBaseCostInYen()));
				
				if("".equals(m_strProcAdjmtAmtInYen))
					m_strProcEndCostInYen = df.format(new Double(adjAmtLdDtDVO.getM_strProcessEndCostInYen()));
				else {
					Double adjmtAmount = m_strProcAdjmtAmtInYen!=null ? new Double(m_strProcAdjmtAmtInYen) : 0;
					m_strProcEndCostInYen = df.format(new Double(adjAmtLdDtDVO.getM_strProcessEndCostInYen()) + adjmtAmount);
				}
				selectedReviewPartCost.setM_strProcessEndCostInYen(m_strProcEndCostInYen);
				
				m_strPurEndCostInYen = df.format(new Double(adjAmtLdDtDVO.getM_strPurchaseEndCostInYen()));
				selectedReviewPartCost.setM_strPurchaseEndCostInYen(m_strPurEndCostInYen);
				
				m_strPartQuoteProcessInYen = df.format(new Double(adjAmtLdDtDVO.getM_strPartQuoteProcessInYen()));
				selectedReviewPartCost.setM_strPartQuoteProcessInYen(m_strPartQuoteProcessInYen);
				
				m_strPartQuotePurInYen = df.format(new Double(adjAmtLdDtDVO.getM_strPartQuotePurchaseInYen()));
				selectedReviewPartCost.setM_strPartQuotePurchaseInYen(m_strPartQuotePurInYen);
			}
			
			m_strProcAdjustedAmt = df.format(new BigDecimal(!Utility.isStringNullOrEmpty(m_strBaseCost)?m_strBaseCost:"0").add(new BigDecimal(Utility.isStringNullOrEmpty(m_strAdjAmtReview)?"0":m_strAdjAmtReview)));
			m_strProcAdjustedAmtInYen = df.format(new BigDecimal(!Utility.isStringNullOrEmpty(m_strBaseCostInYen)?m_strBaseCostInYen:"0").add(new BigDecimal(Utility.isStringNullOrEmpty(m_strProcAdjmtAmtInYen)?"0":m_strProcAdjmtAmtInYen)));
			
			m_strPurAdjustedAmt = df.format(new BigDecimal(!Utility.isStringNullOrEmpty(selectedReviewPartCost.getM_strPurchaseBaseCost())?selectedReviewPartCost.getM_strPurchaseBaseCost():"0").add(new BigDecimal(Utility.isStringNullOrEmpty(m_strPurAdjmtAmt)?"0":m_strPurAdjmtAmt)));
			m_strPurAdjustedAmtInYen = df.format(new BigDecimal(!Utility.isStringNullOrEmpty(selectedReviewPartCost.getM_strPurchaseBaseCostInYen())?selectedReviewPartCost.getM_strPurchaseBaseCostInYen():"0").add(new BigDecimal(Utility.isStringNullOrEmpty(m_strPurAdjmtAmtInYen)?"0":m_strPurAdjmtAmtInYen)));
			
			populateCostChangesGrid(selectedReviewPartCost);
			BigDecimal currMnthCostChngInYen = new BigDecimal(0.0000);
			if(null != m_lReviewEventCostChgList){
				BigDecimal b_adjBegDrwCst = new BigDecimal(m_strProcAdjustedAmt);
				costChangeUpdateValue = new BigDecimal(0);
				for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
					
						costChangeUpdateValue = costChangeUpdateValue.add(costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
						currMnthCostChngInYen = currMnthCostChngInYen.add(costChangesDVO.getM_bigCostChangeAmtInYen() != null ? costChangesDVO.getM_bigCostChangeAmtInYen() : new BigDecimal(0.0000));

				}
				selectedReviewPartCost.setM_strNewProcessCost(df.format(costChangeUpdateValue.add(b_adjBegDrwCst)));
				m_strNewProcessCost =  df.format(costChangeUpdateValue.add(b_adjBegDrwCst));
			}
			selectedReviewPartCost.setM_strCurrMnthCstChngInYen(df.format(currMnthCostChngInYen));
			
			currMnthCostChngInYen = new BigDecimal(0.0000);
			if(null != m_lReviewEventPurCostChgList){
				BigDecimal b_calcCostChange = new BigDecimal(0);
				BigDecimal b_adjBegDrwCst = new BigDecimal(m_strPurAdjustedAmt);
				for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventPurCostChgList){
				
						b_calcCostChange = b_calcCostChange.add(costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
						currMnthCostChngInYen = currMnthCostChngInYen.add(costChangesDVO.getM_bigCostChangeAmtInYen() != null ? costChangesDVO.getM_bigCostChangeAmtInYen() : new BigDecimal(0.0000));
				
				}
				selectedReviewPartCost.setM_strNewPurchaseBaseCost(df.format(b_calcCostChange.add(b_adjBegDrwCst)));//PCCs + Adjusted BC
				m_strNewPurchaseCost = df.format(b_calcCostChange.add(b_adjBegDrwCst));
			}
			selectedReviewPartCost.setM_strCurrMnthPurCstChngInYen(df.format(currMnthCostChngInYen));
			
			
			BigDecimal pqpc = !Utility.isStringNullOrEmpty(m_strPartQuoteProcess) ? new BigDecimal(m_strPartQuoteProcess) : defaultDeciValue;
			m_strProcessTba = df.format(!Utility.isStringNullOrEmpty(m_strNewProcessCost) ? new BigDecimal(m_strNewProcessCost).subtract(pqpc) : defaultDeciValue.subtract(pqpc));
			
			
			BigDecimal pqpcInYen = !Utility.isStringNullOrEmpty(m_strPartQuoteProcessInYen) ? new BigDecimal(m_strPartQuoteProcessInYen) : defaultDeciValue;
			m_strProcTbaInYen = df.format(!Utility.isStringNullOrEmpty(m_strProcEndCostInYen) ? new BigDecimal(m_strProcEndCostInYen).subtract(pqpcInYen) : defaultDeciValue.subtract(pqpcInYen));
			
			
			BigDecimal purPqpc = !Utility.isStringNullOrEmpty(m_strPartQuotePurchase) ? new BigDecimal(m_strPartQuotePurchase) : defaultDeciValue;
			m_strPurchaseTba = df.format(!Utility.isStringNullOrEmpty(m_strNewPurchaseCost) ? new BigDecimal(m_strNewPurchaseCost).subtract(purPqpc) : defaultDeciValue.subtract(purPqpc));
			
			
			BigDecimal purPqpcInYen = !Utility.isStringNullOrEmpty(m_strPartQuotePurInYen) ? new BigDecimal(m_strPartQuotePurInYen) : defaultDeciValue;
			m_strPurTbaInYen = df.format(!Utility.isStringNullOrEmpty(m_strPurEndCostInYen) ? new BigDecimal(m_strPurEndCostInYen).subtract(purPqpcInYen) : defaultDeciValue.subtract(purPqpcInYen));
			
			BigDecimal b_TBAd = new BigDecimal(selectedReviewPartCost.getM_strNewProcessCost()).subtract(new BigDecimal(selectedReviewPartCost.getM_strPartQuoteProcess()));
			Double d_TBAd = b_TBAd.doubleValue();
			selectedReviewPartCost.setM_strTBA(df.format(d_TBAd));
			
		}
		else if("E2CE".equals(cmsCode)){

			if(!Utility.isStringNullOrEmpty(m_strSupplierNoReview) && m_strSupplierNoReview.contains("JN")){
				m_bIsJapanPart = true;
			}
			
			m_strMonthlyEndCost = selectedReviewPartCost.getM_strMonthlyEndCost();
			m_strBaseCost = selectedReviewPartCost.getM_strE2Cost();
			
			ResponseDVO responseDVO = populateAdjAmtLoadDate(selectedReviewPartCost);
			DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);
			if(responseDVO != null) {
				EventPartCostDVO adjAmtLdDtDVO = (EventPartCostDVO) responseDVO.getM_abstractDVO();
				m_strE2AdjmtAmt = Utility.isStringNullOrEmpty(adjAmtLdDtDVO.getM_strAdjAmtReview()) || adjAmtLdDtDVO.getM_strAdjAmtReview().equals("0") ? "" : adjAmtLdDtDVO.getM_strAdjAmtReview();
				m_strEventLoadDt = null != adjAmtLdDtDVO.getM_strEventLoadDate()? adjAmtLdDtDVO.getM_strEventLoadDate() : "";
				m_strE2AdjmtAmtInYen = Utility.isStringNullOrEmpty(adjAmtLdDtDVO.getM_strAdjAmtReviewInYen()) || "0".equals(adjAmtLdDtDVO.getM_strAdjAmtReviewInYen()) ? "" : adjAmtLdDtDVO.getM_strAdjAmtReviewInYen();
				
				m_strBaseCostInYen = df.format(!Utility.isStringNullOrEmpty(adjAmtLdDtDVO.getM_strE2CostInYen()) ? new Double(adjAmtLdDtDVO.getM_strE2CostInYen()) : "0");
				selectedReviewPartCost.setM_strE2CostInYen(m_strBaseCostInYen);
				
				m_strMonthlyEndCostInYen = df.format(!Utility.isStringNullOrEmpty(adjAmtLdDtDVO.getM_strE2CostInYen()) ? new Double(adjAmtLdDtDVO.getM_strMonthlyEndCostInYen()) : "0");
				selectedReviewPartCost.setM_strMonthlyEndCostInYen(m_strMonthlyEndCostInYen);
			}
			
			m_strE2AdjustedAmt = df.format(new BigDecimal(!Utility.isStringNullOrEmpty(m_strBaseCost)?m_strBaseCost:"0").add(new BigDecimal(!Utility.isStringNullOrEmpty(m_strE2AdjmtAmt)?m_strE2AdjmtAmt:"0")));
			m_strE2AdjustedAmtInYen = df.format(new BigDecimal(!Utility.isStringNullOrEmpty(m_strBaseCostInYen)?m_strBaseCostInYen:"0").add(new BigDecimal(!Utility.isStringNullOrEmpty(m_strE2AdjmtAmtInYen)?m_strE2AdjmtAmtInYen:"0")));
			
			populateCostChangesGridE2ce(selectedReviewPartCost);
			
			BigDecimal b_adjBegDrwCst = new BigDecimal(m_strE2AdjustedAmt);
			BigDecimal b_adjBegDrwCstInYen = new BigDecimal(m_strE2AdjustedAmtInYen);
			BigDecimal currMnthCostChng = new BigDecimal(0.0000);
			BigDecimal currMnthCostChngInYen = new BigDecimal(0.0000);
			if(null != m_lReviewEventCostChgList){
				for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){

						currMnthCostChng = currMnthCostChng.add(costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
						currMnthCostChngInYen = currMnthCostChngInYen.add(costChangesDVO.getM_bigCostChangeAmtInYen() != null ? costChangesDVO.getM_bigCostChangeAmtInYen() : new BigDecimal(0.0000));

				}
			}
			selectedReviewPartCost.setM_strNewE2Cost(currMnthCostChng.add(b_adjBegDrwCst).toString());
			m_strNewE2CostInYen = currMnthCostChngInYen.add(b_adjBegDrwCstInYen).toString();
			selectedReviewPartCost.setM_strNewE2CostInYen(m_strNewE2CostInYen);
			
			m_strE2Tba = "";
			BigDecimal newE2Cost = !Utility.isStringNullOrEmpty(selectedReviewPartCost.getM_strNewE2Cost()) ? new BigDecimal(selectedReviewPartCost.getM_strNewE2Cost()) : defaultDeciValue;
			BigDecimal b_tba = newE2Cost.subtract(!Utility.isStringNullOrEmpty(m_strMonthlyEndCost) ? new BigDecimal(m_strMonthlyEndCost) : new BigDecimal(0));
			m_strE2Tba = b_tba.toString();
			
			m_strE2TbaInYen = "";
			BigDecimal newE2CostInYen = !Utility.isStringNullOrEmpty(selectedReviewPartCost.getM_strNewE2CostInYen()) ? new BigDecimal(selectedReviewPartCost.getM_strNewE2CostInYen()) : defaultDeciValue;
			BigDecimal b_tba_in_yen = newE2CostInYen.subtract(!Utility.isStringNullOrEmpty(m_strMonthlyEndCostInYen) ? new BigDecimal(m_strMonthlyEndCostInYen) : new BigDecimal(0));
			m_strE2TbaInYen = b_tba_in_yen.toString();
		}
		
		if("E2CE".equals(cmsCode) || "MPCE".equals(cmsCode) || "NMCE".equals(cmsCode)){
			if(!m_bEditableFields){
				for(ReviewEventCostChangesDVO reviewEventCostChangesDVO : m_lReviewEventCostChgList){
					reviewEventCostChangesDVO.setM_bIsProcCodeEditable(false);
					reviewEventCostChangesDVO.setM_bIsProcReasonEditable(false);
					reviewEventCostChangesDVO.setM_bIsProcEffDateEditable(false);
					reviewEventCostChangesDVO.setM_bIsProcCommentsEditable(false);
					reviewEventCostChangesDVO.setM_bIsAmtEditable(false);
					reviewEventCostChangesDVO.setM_bShowComments(true);
				}
			}
		}
		
		RequestContext.getCurrentInstance().update("@form:massProdCostTabPanel_content");
		RequestContext.getCurrentInstance().update("@form:costChangesGrid");

		logger.debug("\n Exiting getReviewEventCostDetails method ");
	}
	
	/*
	 * This method is called when event name is selected.
	 * Based on the selected event name corresponding CMS Item Code is retrieved.
	 */
	public void eventValueChange(AjaxBehaviorEvent event){
		try{
		/*****************************************/	
			logger.info("\n Check Event Name Point 1:Name="+m_strDummyEventName);
if(m_strDummyEventName == null || (m_strDummyEventName != null && m_strDummyEventName.equalsIgnoreCase("")) ){
	
	m_strEventName = null;
	m_strItemEventCode = null;
	m_bigEventRevision = null;
	m_strEventDesc = null;
	
} else{
	String strEventName = m_strDummyEventName;
	if(strEventName == m_strDummyEventName){
		m_strEventName = (String)((HashMap)m_hmpEventDetail.get(m_strDummyEventName)).get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_NAME_COLUMN);
		m_strItemEventCode = (String)((HashMap)m_hmpEventDetail.get(m_strDummyEventName)).get(ApplicationConstantsIF.APP_CONSTANTS.PH_CMS_ITEM_CODE_COLUMN);
		m_bigEventRevision = (BigDecimal)((HashMap)m_hmpEventDetail.get(m_strDummyEventName)).get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_REV_NO_COLUMN);
		m_strEventDesc = (String)((HashMap)m_hmpEventDetail.get(m_strDummyEventName)).get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_TEXT_COLUMN);
		m_bDisableLevelSupply = true;
		if("MPCE".equalsIgnoreCase(m_strItemEventCode) || "NMCE".equalsIgnoreCase(m_strItemEventCode))
			m_bDisableLevelSupply = false;
		//This Code is commented as for Payment Currency should not be cleared off in any case

	}
	
	
	
}

/*******************************/

		} catch(Exception e){
			e.printStackTrace();
		}

	}
	
	public boolean onEffDateChange(ReviewEventCostChangesDVO costChangeDVO){
		
		m_strOnChangeOf = "date";
		selectedReviewEventCostChanges = costChangeDVO;
		List<String> formatList = new ArrayList<String>();
		int len = 0;
		String [] comp = null;
		int seperatorCount = 0;
		boolean isValid = false;
		if(null != costChangeDVO.getM_strNewQuoteDate() && !costChangeDVO.getM_strNewQuoteDate().isEmpty()) {
			len = costChangeDVO.getM_strNewQuoteDate().length();
			if(costChangeDVO.getM_strNewQuoteDate().contains("-")){
				comp = costChangeDVO.getM_strNewQuoteDate().split("-");
			} else {
				comp = costChangeDVO.getM_strNewQuoteDate().split("/");
			}
			
			seperatorCount = null != comp ? comp.length : 0;
			if(seperatorCount == 1){
				if(len <= 5){
					formatList.add("MM-dd");
					formatList.add("MM/dd");
					formatList.add("dd-MM");
					formatList.add("dd/MM");
					formatList.add("yy/MM");
					formatList.add("yy-MM");
				} else if(len > 5 &&  len <= 7){
					formatList.add("MM/yyyy");
					formatList.add("MM-yyyy");
					formatList.add("yyyy/MM");
					formatList.add("yyyy-MM");
				}
			} else {
				formatList.add("MM-dd-yy");
				formatList.add("MM/dd/yy");
				formatList.add("yy-MM-dd");
				formatList.add("yy/MM/dd");
				formatList.add("dd-MM-yy");
				formatList.add("dd/MM/yy");
				formatList.add("MM-dd-yyyy");
				formatList.add("MM/dd/yyyy");
				formatList.add("dd-MM-yyyy");
				formatList.add("dd/MM/yyyy");
				formatList.add("yyyy-MM-dd");
				formatList.add("yyyy/MM/dd");
				formatList.add("yyyy-dd-MM");
				formatList.add("yyyy/dd/MM");
			}
			String strDate = Utility.getReqdDate(costChangeDVO.getM_strNewQuoteDate(), formatList, false);
			
			logger.debug("str date : "+strDate);
			

			RequestContext requestContext = RequestContext.getCurrentInstance();
			if(null != strDate && !strDate.isEmpty()){
					java.util.Date date = (java.util.Date) Utility.convertStringToUtilDate(strDate, "MM/dd/yyyy");
					strDate = Utility.convertFromUtilDateToStr(date, "MM/dd/yyyy");
					costChangeDVO.setM_strNewQuoteDate(strDate);
					isValid = true;
					requestContext.addCallbackParam("valid", true);
					
					if("MPCE".equals(selectedReviewPartCost.getM_strItemEventCode()) || "NMCE".equals(selectedReviewPartCost.getM_strItemEventCode()))
						processProcessCostChanges();
					else if("E2CE".equals(selectedReviewPartCost.getM_strItemEventCode())){
						processCostChangesE2ce();
					}
			}else{
				addMessage(FacesMessage.SEVERITY_WARN, "Enter valid Effective Date" , null, null);
				isValid = false;
				requestContext.addCallbackParam("valid", false);
			}
		}
		return isValid;
	}
	
	
	
	
	public boolean onEffDateRange(ReviewEventCostChangesDVO costChangeDVO){
		
		m_strOnChangeOf = "date";
		selectedReviewEventCostChanges = costChangeDVO;
		List<String> formatList = new ArrayList<String>();
		int len = 0;
		String [] comp = null;
		int seperatorCount = 0;
		boolean isValid = true;
		if(null != costChangeDVO.getM_strNewQuoteDate() && !costChangeDVO.getM_strNewQuoteDate().isEmpty()) {
			len = costChangeDVO.getM_strNewQuoteDate().length();
			if(costChangeDVO.getM_strNewQuoteDate().contains("-")){
				comp = costChangeDVO.getM_strNewQuoteDate().split("-");
			} else {
				comp = costChangeDVO.getM_strNewQuoteDate().split("/");
			}
			
			seperatorCount = null != comp ? comp.length : 0;
			if(seperatorCount == 1){
				if(len <= 5){
					formatList.add("MM-dd");
					formatList.add("MM/dd");
					formatList.add("dd-MM");
					formatList.add("dd/MM");
					formatList.add("yy/MM");
					formatList.add("yy-MM");
				} else if(len > 5 &&  len <= 7){
					formatList.add("MM/yyyy");
					formatList.add("MM-yyyy");
					formatList.add("yyyy/MM");
					formatList.add("yyyy-MM");
				}
			} else {
				formatList.add("MM-dd-yy");
				formatList.add("MM/dd/yy");
				formatList.add("yy-MM-dd");
				formatList.add("yy/MM/dd");
				formatList.add("dd-MM-yy");
				formatList.add("dd/MM/yy");
				formatList.add("MM-dd-yyyy");
				formatList.add("MM/dd/yyyy");
				formatList.add("dd-MM-yyyy");
				formatList.add("dd/MM/yyyy");
				formatList.add("yyyy-MM-dd");
				formatList.add("yyyy/MM/dd");
				formatList.add("yyyy-dd-MM");
				formatList.add("yyyy/dd/MM");
			}
			String strDate = Utility.getReqdDate(costChangeDVO.getM_strNewQuoteDate(), formatList, false);
			
			logger.debug("str date : "+strDate);
			

			RequestContext requestContext = RequestContext.getCurrentInstance();
			if(null != strDate && !strDate.isEmpty()){
				/**
				 * #######CPT-312#######
				 * Checking if the date is in the current KI and the dates' month is not greater then current events month
				 * Added an if condition and the existing code block moved it to the else block
				 */
				int currentMonth=Integer.parseInt(m_strEventName.substring(4, 6));
				int currentYear=Integer.parseInt(m_strEventName.substring(0, 4));
				
				//CPT-402  - modifying if condition to allow previous KI effective date. Do not allow future date
				
				if(convertYearMonthToKIYear(currentYear, currentMonth)< convertYearMonthToKIYear(Integer.parseInt(strDate.split("/")[2]),Integer.parseInt(strDate.split("/")[0])) 
						|| (convertYearMonthToKIYear(currentYear, currentMonth)==convertYearMonthToKIYear(Integer.parseInt(strDate.split("/")[2]),Integer.parseInt(strDate.split("/")[0])) 
							&& checkIfMonthIsGreaterThanCurrent(currentMonth, Integer.parseInt(strDate.split("/")[0]))
								)
						)
				{
					isValid = false;
				} 
			}
		}
		return isValid;
	}
	
	
	
	
	
	
	
	
	
	public void onEventNameChange() {
		
		if(m_strDummyEventNamePrdVol == null || (m_strDummyEventNamePrdVol != null && m_strDummyEventNamePrdVol.equalsIgnoreCase("")) ){
			
			m_strEventNamePrdVol = null;
			m_strItemEventCode = null;
			m_bigEventRevision = null;
			m_strEventDesc = null;
			
		} else{
			m_strEventNamePrdVol = (String)((HashMap)m_hmpItemCostCodePrdVol.get(m_strDummyEventNamePrdVol)).get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_NAME_COLUMN);
				m_strItemEventCode = (String)((HashMap)m_hmpItemCostCodePrdVol.get(m_strDummyEventNamePrdVol)).get(ApplicationConstantsIF.APP_CONSTANTS.PH_CMS_ITEM_CODE_COLUMN);
				m_bigEventRevision = (BigDecimal)((HashMap)m_hmpItemCostCodePrdVol.get(m_strDummyEventNamePrdVol)).get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_REV_NO_COLUMN);
				m_strEventDesc = (String)((HashMap)m_hmpItemCostCodePrdVol.get(m_strDummyEventNamePrdVol)).get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_TEXT_COLUMN);

				populateEventProdVolDropdowns (true, true, true, true);
				
				m_strPlantLocPrdVol = null;
				m_strModelPrdVol = null;
				m_strTypePrdVol = null;		
				m_strOptionPrdVol = null;
		}	
		
		
		
	}
	
	public void onPlantLocChange() {
		if(m_strPlantLocPrdVol != null && m_strPlantLocPrdVol.equalsIgnoreCase(""))
			m_strPlantLocPrdVol = null;
		
		populateEventProdVolDropdowns (false, true, true, true);
		
		m_strModelPrdVol = null;
		m_strTypePrdVol = null;		
		m_strOptionPrdVol = null;
		
	}
	public void onModelChange(){
		
		logger.debug("\n Entering onModelChange() ");
		
		if(m_strModelPrdVol != null && m_strModelPrdVol.equalsIgnoreCase(""))
			m_strModelPrdVol = null;
				
		populateEventProdVolDropdowns(false, false, true, true);
	
		m_strTypePrdVol = null;		
		m_strOptionPrdVol = null;
		
		logger.debug("\n Exiting onModelChange() ");	
	}
	
	public void onEventMTCTypeChange(){
		
		logger.debug("\n Entering onEventMTCTypeChange() ");
		
		if(m_strTypePrdVol != null && m_strTypePrdVol.equalsIgnoreCase(""))
			m_strTypePrdVol = null;
				
		populateEventProdVolDropdowns(false, false, false, true);
		
		m_strOptionPrdVol = null;
	
		logger.debug("\n Exiting onEventMTCTypeChange() ");	
	}
	
	
	/*
	 * This method is called when event name is selected in event prod vol search page.
	 * Based on the selected event name, desc is loaded and plant location is populated.
	 */
	public void eventValuePrdVolChange(AjaxBehaviorEvent event){
		try{

			String strEventName = (String) ((UIOutput)event.getSource()).getValue();
			if(strEventName == m_strEventNamePrdVol){
				Map obj = (Map) m_hmpItemCostCodePrdVol.get(strEventName);
				m_strEventNameValue = (String)obj.get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_NAME);
				m_strItemEventCode = (String) obj.get(ApplicationConstantsIF.APP_CONSTANTS.PH_CMS_ITEM_CODE_COLUMN);
				m_bigEventRevision = (BigDecimal)obj.get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_REV_NO_COLUMN);
				m_strEventDesc = (String) obj.get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_TEXT_COLUMN);
				
				//------------------------------------------------------------------------------------//
				//get Plant Loc dropdown
				ResponseDVO responseDVO = null;
				RequestDVO requestDVO =  new RequestDVO();
				List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
				AbstractDVO abstractDVO = new AbstractDVO();
				//Dropdown object for event stage code
				DropdownDVO objDD = null;
				objDD = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.PLANT_LOCATION_DROPDOWN,
						  EventProcessingSQLIF.PLANT_LOCATION_PRD_VOL_DD,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN,new Object[]{m_strEventNameValue,m_bigEventRevision});

				inList.add(objDD);

				abstractDVO.setObject(inList);
				requestDVO.setM_abstractDVO(abstractDVO);
				
				try {
					responseDVO = eventProcessingService.populateDropdown(requestDVO);
				} catch (ApplicationException appExce) {
					handleApplicationException(appExce);
				}
				
				LinkedHashMap<String,LinkedHashMap<Object,Object>> outMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
				m_hmpPlantLocPrdVolMap = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.PLANT_LOCATION_DROPDOWN);

				//----------------------------------------------------------------------------//
				
				//get Model dropdown
				ResponseDVO responseModDVO = null;
				RequestDVO requestModDVO =  new RequestDVO();
				List<DropdownDVO> inModelList = new ArrayList<DropdownDVO>();
				AbstractDVO abstractModDVO = new AbstractDVO();
				//Dropdown object for event stage code
				DropdownDVO objModDD = null;
				objModDD = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.MODEL_NAME_DROPDOWN,
						  EventProcessingSQLIF.MODEL_PRD_VOL_DD_1,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_MODEL_COLUMN,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_MODEL_COLUMN,new Object[]{m_strEventNameValue,m_bigEventRevision});

				inModelList.add(objModDD);

				abstractModDVO.setObject(inModelList);
				requestModDVO.setM_abstractDVO(abstractModDVO);
				
				try {
					responseModDVO = eventProcessingService.populateDropdown(requestModDVO);
				} catch (ApplicationException appExce) {
					handleApplicationException(appExce);
				}
				
				LinkedHashMap<String,LinkedHashMap<Object,Object>> outModMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseModDVO.getM_abstractDVO().getObject();
				m_hmpModelPrdVolMap = outModMap.get(ApplicationConstantsIF.APP_CONSTANTS.MODEL_NAME_DROPDOWN);

				//-------------------------------------------------------------------------------------------//
				
				
				//get Type dropdown
				ResponseDVO responseTypDVO = null;
				RequestDVO requestTypDVO =  new RequestDVO();
				List<DropdownDVO> inTypeList = new ArrayList<DropdownDVO>();
				AbstractDVO abstractTypDVO = new AbstractDVO();
				//Dropdown object for event stage code
				DropdownDVO objTypDD = null;
				objTypDD = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.TYPE_DROPDOWN,
						  EventProcessingSQLIF.TYPE_PRD_VOL_DD_1,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_MTC_TYPE_COLUMN,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_MTC_TYPE_COLUMN,new Object[]{m_strEventNameValue,m_bigEventRevision});

				inTypeList.add(objTypDD);

				abstractTypDVO.setObject(inTypeList);
				requestTypDVO.setM_abstractDVO(abstractTypDVO);
				
				try {
					responseTypDVO = eventProcessingService.populateDropdown(requestTypDVO);
				} catch (ApplicationException appExce) {
					handleApplicationException(appExce);
				}
				
				LinkedHashMap<String,LinkedHashMap<Object,Object>> outTypMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseTypDVO.getM_abstractDVO().getObject();
				m_hmpTypePrdVolMap = outTypMap.get(ApplicationConstantsIF.APP_CONSTANTS.TYPE_DROPDOWN);

				//-------------------------------------------------------------------------------------------//
				
				
				//get Option dropdown
				ResponseDVO responseOptDVO = null;
				RequestDVO requestOptDVO =  new RequestDVO();
				List<DropdownDVO> inOptionList = new ArrayList<DropdownDVO>();
				AbstractDVO abstractOptDVO = new AbstractDVO();
				//Dropdown object for event stage code
				DropdownDVO objOptDD = null;
				objOptDD = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.OPTION_DROPDOWN,
						  EventProcessingSQLIF.OPTION_PRD_VOL_DD_1,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_OPTION_COLUMN,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_OPTION_COLUMN,new Object[]{m_strEventNameValue,m_bigEventRevision});

				inOptionList.add(objOptDD);

				abstractOptDVO.setObject(inOptionList);
				requestOptDVO.setM_abstractDVO(abstractOptDVO);
				
				try {
					responseOptDVO = eventProcessingService.populateDropdown(requestOptDVO);
				} catch (ApplicationException appExce) {
					handleApplicationException(appExce);
				}
				
				LinkedHashMap<String,LinkedHashMap<Object,Object>> outOptMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseOptDVO.getM_abstractDVO().getObject();
				m_hmpOptionPrdVolMap = outOptMap.get(ApplicationConstantsIF.APP_CONSTANTS.TYPE_DROPDOWN);

				//-------------------------------------------------------------------------------------------//
				
			}
		} catch(Exception e){
			e.printStackTrace();
		}

	}
	/*
	 * This method is called on selecting Plant Loc.
	 * This method populates the Model based onevent name, rev and Plant selected.
	 */
	public void populateModelPrdVol(AjaxBehaviorEvent event){
		String strPlant = (String) ((UIOutput)event.getSource()).getValue();
		if(strPlant == m_strPlantLocPrdVol){
			
			String strPlantCode = m_strPlantLocPrdVol.substring(0, 1);
			//------------------------------------------------------------------------------------------------//
			//Model dropdown  when Event Name, Rev and Plant Loc are all selected
			if((null != m_strEventNameValue && !(m_strEventNameValue.equals(""))) && (null != m_bigEventRevision && !(m_bigEventRevision.equals(""))) && (null != strPlantCode && !(strPlantCode.equals(""))) ){
				ResponseDVO responseDVO = null;
				RequestDVO requestDVO =  new RequestDVO();
				List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
				AbstractDVO abstractDVO = new AbstractDVO();
				//Dropdown object for event stage code
				DropdownDVO objDD = null;
				objDD = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.MODEL_NAME_DROPDOWN,
						  EventProcessingSQLIF.MODEL_PRD_VOL_DD,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_MODEL_COLUMN,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_MODEL_COLUMN,new Object[]{m_strEventNameValue,m_bigEventRevision,strPlantCode});

				inList.add(objDD);

				abstractDVO.setObject(inList);
				requestDVO.setM_abstractDVO(abstractDVO);
				
				try {
					responseDVO = eventProcessingService.populateDropdown(requestDVO);
				} catch (ApplicationException appExce) {
					handleApplicationException(appExce);
				}
				LinkedHashMap<String,LinkedHashMap<Object,Object>> outMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
				m_hmpModelPrdVolMap = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.MODEL_NAME_DROPDOWN);
				
				//get Type Dropdown when all values selected 
				
				ResponseDVO responseTypDVO = null;
				RequestDVO requestTypDVO =  new RequestDVO();
				List<DropdownDVO> inTypeList = new ArrayList<DropdownDVO>();
				AbstractDVO abstractTypDVO = new AbstractDVO();
				//Dropdown object for event stage code
				DropdownDVO objTypDD = null;
				objTypDD = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.TYPE_DROPDOWN,
						  EventProcessingSQLIF.TYPE_PRD_VOL_DD_2,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_MTC_TYPE_COLUMN,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_MTC_TYPE_COLUMN,new Object[]{m_strEventNameValue,m_bigEventRevision,strPlantCode});

				inTypeList.add(objTypDD);

				abstractTypDVO.setObject(inTypeList);
				requestTypDVO.setM_abstractDVO(abstractTypDVO);
				
				try {
					responseTypDVO = eventProcessingService.populateDropdown(requestTypDVO);
				} catch (ApplicationException appExce) {
					handleApplicationException(appExce);
				}
				
				LinkedHashMap<String,LinkedHashMap<Object,Object>> outTypMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseTypDVO.getM_abstractDVO().getObject();
				m_hmpTypePrdVolMap = outTypMap.get(ApplicationConstantsIF.APP_CONSTANTS.TYPE_DROPDOWN);
								
				//get Option Dropdown when all values selected
				ResponseDVO responseOptDVO = null;
				RequestDVO requestOptDVO =  new RequestDVO();
				List<DropdownDVO> inOptionList = new ArrayList<DropdownDVO>();
				AbstractDVO abstractOptDVO = new AbstractDVO();
				//Dropdown object for event stage code
				DropdownDVO objOptDD = null;
				objOptDD = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.OPTION_DROPDOWN,
						  EventProcessingSQLIF.OPTION_PRD_VOL_DD_2,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_OPTION_COLUMN,
						  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_OPTION_COLUMN,new Object[]{m_strEventNameValue,m_bigEventRevision,strPlantCode});

				inOptionList.add(objOptDD);

				abstractOptDVO.setObject(inOptionList);
				requestOptDVO.setM_abstractDVO(abstractOptDVO);
				
				try {
					responseOptDVO = eventProcessingService.populateDropdown(requestOptDVO);
				} catch (ApplicationException appExce) {
					handleApplicationException(appExce);
				}
				
				LinkedHashMap<String,LinkedHashMap<Object,Object>> outOptMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseOptDVO.getM_abstractDVO().getObject();
				m_hmpOptionPrdVolMap = outOptMap.get(ApplicationConstantsIF.APP_CONSTANTS.TYPE_DROPDOWN);

			}// end of If stmt
			//-------------------------------------------------------------------------------------------//
			// only Plant loc is selected and event name and rev is empty
			if((null != strPlantCode && !(strPlantCode.equals(""))) && (!(null != m_strEventNameValue) && m_strEventNameValue.equals("")) && (!(null != m_bigEventRevision) && m_bigEventRevision.equals("")) ){

			}// end of If stmt
			
			
		}
	}
	
	/*
	 * This method is called on selecting Model.
	 * This method populates the Type based on event name, rev, Plant and Model selected.
	 */
	public void populateTypePrdVol(AjaxBehaviorEvent event){
		logger.debug("\n Entering EventProcessingBackingBean.populateTypePrdVol() ");
		String strModel = (String) ((UIOutput)event.getSource()).getValue();
		
		if(strModel == m_strModelPrdVol){
			String strPlantCode = m_strPlantLocPrdVol.substring(0, 1);
			ResponseDVO responseDVO = null;
			RequestDVO requestDVO =  new RequestDVO();
			List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
			AbstractDVO abstractDVO = new AbstractDVO();
			//Dropdown object for event stage code
			DropdownDVO objDD = null;
			objDD = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.TYPE_DROPDOWN,
					  EventProcessingSQLIF.TYPE_PRD_VOL_DD,
					  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_MTC_TYPE_COLUMN,
					  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_MTC_TYPE_COLUMN,new Object[]{m_strEventNameValue,m_bigEventRevision,strPlantCode,m_strModelPrdVol});

			inList.add(objDD);

			abstractDVO.setObject(inList);
			requestDVO.setM_abstractDVO(abstractDVO);
			
			try {
				responseDVO = eventProcessingService.populateDropdown(requestDVO);
			} catch (ApplicationException appExce) {
				handleApplicationException(appExce);
			}
			LinkedHashMap<String,LinkedHashMap<Object,Object>> outMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
			m_hmpTypePrdVolMap = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.TYPE_DROPDOWN);
		}
		logger.debug("\n Exiting EventProcessingBackingBean.populateTypePrdVol() ");
	}
	
	public void populateOptionPrdVol(AjaxBehaviorEvent event){
		logger.debug("\n Entering EventProcessingBackingBean.populateOptionPrdVol() ");
		String strType = (String) ((UIOutput)event.getSource()).getValue();
		
		if(strType == m_strTypePrdVol){
			String strPlantCode = m_strPlantLocPrdVol.substring(0, 1);
			ResponseDVO responseDVO = null;
			RequestDVO requestDVO =  new RequestDVO();
			List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
			AbstractDVO abstractDVO = new AbstractDVO();
			//Dropdown object for event stage code
			DropdownDVO objDD = null;
			objDD = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.OPTION_DROPDOWN,
					  EventProcessingSQLIF.OPTION_PRD_VOL_DD,
					  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_OPTION_COLUMN,
					  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_OPTION_COLUMN,new Object[]{m_strEventNameValue,m_bigEventRevision,strPlantCode,m_strModelPrdVol,m_strTypePrdVol});

			inList.add(objDD);

			abstractDVO.setObject(inList);
			requestDVO.setM_abstractDVO(abstractDVO);
			
			try {
				responseDVO = eventProcessingService.populateDropdown(requestDVO);
			} catch (ApplicationException appExce) {
				handleApplicationException(appExce);
			}
			LinkedHashMap<String,LinkedHashMap<Object,Object>> outMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
			m_hmpOptionPrdVolMap = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.OPTION_DROPDOWN);
		}
		
		logger.debug("\n Exiting EventProcessingBackingBean.populateOptionPrdVol() ");
	}
	
	
//here
	public void populateEventProdVolDropdowns(Boolean plantLocDD, Boolean modelDD, Boolean mtcTypeDD, Boolean mtcOptionDD) { 
	logger.debug("\n Entering populateDropdowns() ");
	
	RequestDVO requestDVO = new RequestDVO();
	ResponseDVO responseDVO = null;
	AbstractDVO abstractDVO = new AbstractDVO();
	List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
	DropdownDVO obj = null;
	
	if(plantLocDD){

		String whereCondStr = "";
		
		if(m_strEventNamePrdVol != null && !m_strEventNamePrdVol.equalsIgnoreCase(""))
				whereCondStr = whereCondStr + " TRIM(ERA.PH_COST_EVENT_NAME) = '"+m_strEventNamePrdVol+"' ";
		
		if(m_bigEventRevision != null){
			
			if(whereCondStr.length() == 0)
				whereCondStr = whereCondStr + " ERA.EVENT_REV_NO = "+m_bigEventRevision+" ";
			else
				whereCondStr = whereCondStr + " AND ERA.EVENT_REV_NO = "+m_bigEventRevision+" ";
		}
				
			obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.PLANT_LOCATION_DROPDOWN,
					  EventProcessingSQLIF.POPULATE_PLANT_LOCATION_PRD_VOL_DD.replace("--WHERE_CONDITION--", (whereCondStr.equalsIgnoreCase("")) ? whereCondStr : " WHERE "+whereCondStr),
					  ApplicationConstantsIF.APP_CONSTANTS.TGT_PLANT_LOC_CODE_COLUMN,
					  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN,null );
			inList.add(obj);
	
	}
	
	if(modelDD){

		String whereCondStr = "";
		
		if(m_strEventNamePrdVol != null && !m_strEventNamePrdVol.equalsIgnoreCase(""))
				whereCondStr = whereCondStr + " TRIM(ERA.PH_COST_EVENT_NAME) = '"+m_strEventNamePrdVol+"' ";
		
		if(m_bigEventRevision != null){
			
			if(whereCondStr.length() == 0)
				whereCondStr = whereCondStr + " ERA.EVENT_REV_NO = "+m_bigEventRevision+" ";
			else
				whereCondStr = whereCondStr + " AND ERA.EVENT_REV_NO = "+m_bigEventRevision+" ";
		}
				
		if(m_strPlantLocPrdVol != null && !m_strPlantLocPrdVol.equalsIgnoreCase("")){
			
			if(whereCondStr.length() == 0)
				whereCondStr = whereCondStr + " TRIM(ERA.TGT_PLANT_LOC_CODE) = '"+m_strPlantLocPrdVol+"' ";
			else
				whereCondStr = whereCondStr + " AND TRIM(ERA.TGT_PLANT_LOC_CODE) = '"+m_strPlantLocPrdVol+"' ";
		}
		
			obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.MTC_MODEL_DROPDOWN,
					  EventProcessingSQLIF.POPULATE_MTC_MODEL_PRD_VOL_DD.replace("--WHERE_CONDITION--", (whereCondStr.equalsIgnoreCase("")) ? whereCondStr : " WHERE "+whereCondStr),
					  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_MODEL_COLUMN,
					  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_MODEL_COLUMN,null );
			inList.add(obj);
	
	}
	
	if(mtcTypeDD){

		String whereCondStr = "";
		
		if(m_strEventNamePrdVol != null && !m_strEventNamePrdVol.equalsIgnoreCase(""))
				whereCondStr = whereCondStr + " TRIM(ERA.PH_COST_EVENT_NAME) = '"+m_strEventNamePrdVol+"' ";
		
		if(m_bigEventRevision != null){
			
			if(whereCondStr.length() == 0)
				whereCondStr = whereCondStr + " ERA.EVENT_REV_NO = "+m_bigEventRevision+" ";
			else
				whereCondStr = whereCondStr + " AND ERA.EVENT_REV_NO = "+m_bigEventRevision+" ";
		}
				
		if(m_strPlantLocPrdVol != null && !m_strPlantLocPrdVol.equalsIgnoreCase("")){
			
			if(whereCondStr.length() == 0)
				whereCondStr = whereCondStr + " TRIM(ERA.TGT_PLANT_LOC_CODE) = '"+m_strPlantLocPrdVol+"' ";
			else
				whereCondStr = whereCondStr + " AND TRIM(ERA.TGT_PLANT_LOC_CODE) = '"+m_strPlantLocPrdVol+"' ";
		}
		
		if(m_strModelPrdVol != null && !m_strModelPrdVol.equalsIgnoreCase("")){
			
			if(whereCondStr.length() == 0)
				whereCondStr = whereCondStr + " TRIM(ERA.TGT_MODEL_DEV_CODE) = '"+m_strModelPrdVol+"' ";
			else
				whereCondStr = whereCondStr + " AND  TRIM(ERA.TGT_MODEL_DEV_CODE) = '"+m_strModelPrdVol+"' ";
		}	
		
			obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.MTC_TYPE_DROPDOWN,
					  EventProcessingSQLIF.POPULATE_MTC_TYPE_PRD_VOL_DD.replace("--WHERE_CONDITION--", (whereCondStr.equalsIgnoreCase("")) ? whereCondStr : " WHERE "+whereCondStr),
					  ApplicationConstantsIF.APP_CONSTANTS.MTC_TYPE_COLUMN,
					  ApplicationConstantsIF.APP_CONSTANTS.MTC_TYPE_COLUMN,null );
			inList.add(obj);
	
	}
	
	if(mtcOptionDD){
		
		String whereCondStr = "";
		
		if(m_strEventNamePrdVol != null && !m_strEventNamePrdVol.equalsIgnoreCase(""))
				whereCondStr = whereCondStr + " TRIM(ERA.PH_COST_EVENT_NAME) = '"+m_strEventNamePrdVol+"' ";
		
		if(m_bigEventRevision != null){
			
			if(whereCondStr.length() == 0)
				whereCondStr = whereCondStr + " ERA.EVENT_REV_NO = "+m_bigEventRevision+" ";
			else
				whereCondStr = whereCondStr + " AND ERA.EVENT_REV_NO = "+m_bigEventRevision+" ";
		}
				
		if(m_strPlantLocPrdVol != null && !m_strPlantLocPrdVol.equalsIgnoreCase("")){
			
			if(whereCondStr.length() == 0)
				whereCondStr = whereCondStr + " TRIM(ERA.TGT_PLANT_LOC_CODE) = '"+m_strPlantLocPrdVol+"' ";
			else
				whereCondStr = whereCondStr + " AND TRIM(ERA.TGT_PLANT_LOC_CODE) = '"+m_strPlantLocPrdVol+"' ";
		}
		
		if(m_strModelPrdVol != null && !m_strModelPrdVol.equalsIgnoreCase("")){
			
			if(whereCondStr.length() == 0)
				whereCondStr = whereCondStr + " TRIM(ERA.TGT_MODEL_DEV_CODE) = '"+m_strModelPrdVol+"' ";
			else
				whereCondStr = whereCondStr + " AND  TRIM(ERA.TGT_MODEL_DEV_CODE) = '"+m_strModelPrdVol+"' ";
		}	
		
		if(m_strTypePrdVol != null && !m_strTypePrdVol.equalsIgnoreCase("")){
			
			if(whereCondStr.length() == 0)
				whereCondStr = whereCondStr + " TRIM(ERA.MTC_TYPE) = '"+m_strTypePrdVol+"' ";
			else
				whereCondStr = whereCondStr + " AND  TRIM(ERA.MTC_TYPE) = '"+m_strTypePrdVol+"' ";
		}
							
			obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.MTC_OPTION_DROPDOWN,
					  EventProcessingSQLIF.POPULATE_MTC_OPTION_PRD_VOL_DD.replace("--WHERE_CONDITION--", (whereCondStr.equalsIgnoreCase("")) ? whereCondStr : " WHERE "+whereCondStr+" AND NOT ERA.MTC_OPTION = ' '"),
					  ApplicationConstantsIF.APP_CONSTANTS.MTC_OPTION_COLUMN,
					  ApplicationConstantsIF.APP_CONSTANTS.MTC_OPTION_COLUMN,null );
			inList.add(obj);
	}
	
	abstractDVO.setObject(inList);
	requestDVO.setM_abstractDVO(abstractDVO);
	
	try{
		responseDVO = eventProcessingService.populateDropdown(requestDVO);
		LinkedHashMap<String,LinkedHashMap<Object,Object>> outMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
		if(plantLocDD)
			m_hmpPlantLocPrdVolMap = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.PLANT_LOCATION_DROPDOWN);
		
		if(modelDD)
			m_hmpModelPrdVolMap = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.MTC_MODEL_DROPDOWN);					
		
		if(mtcTypeDD)
			m_hmpTypePrdVolMap = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.MTC_TYPE_DROPDOWN);		
			
		if(mtcOptionDD)
			m_hmpOptionPrdVolMap = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.MTC_OPTION_DROPDOWN);
		
	} catch(ApplicationException appExce){
		handleApplicationException(appExce);
	}

	logger.debug("\n Exiting populateDropdowns() ");
	
}// end of ss code
	
	
	
	public void displayOkConfirmDialog(String actionParam){
		action = actionParam;
		
		try{
			if(action.equalsIgnoreCase("Ok") || action.equalsIgnoreCase("apply")){
				logger.debug("came inside displayOkConfirmDialog");
				RequestContext requestContext = RequestContext.getCurrentInstance();
				if(validateEventPartCostReviewTest()){
					/**
					 * Project Id: PR03601 CART 2 Phase 2.
					 * Modified as part of Use case: 22 - Perform Cost Maintenance
					 * Check if the underlying event is attached to Budget event
					 */
					if(selectedReviewPartCost.getM_strItemEventCode().equals("MPCE") || selectedReviewPartCost.getM_strItemEventCode().equals("NMCE")){
						
						int cnt = 0;
						for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
							costChangesDVO.setN_rowKeyIdRev(cnt++);
						}
						
						
						StringBuilder recNos = new StringBuilder();
						if(m_lReviewEventCostChgList!=null){
							for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
								//CPT-402 - validate eff date range only id cost is not 0
							if(costChangesDVO.getM_bigCostChangeAmt().compareTo(new BigDecimal(0))!=0){
								if(selectedReviewPartCost.getM_strItemEventCode().equals("MPCE") && !onEffDateRange(costChangesDVO)){
									recNos.append(m_lReviewEventCostChgList.indexOf(costChangesDVO)+1 +",");
								}
								}
							}
						}
																		
						if(recNos.length() != 0){
							selectedReviewEventCostChanges = m_lReviewEventCostChgList.get(Integer.parseInt(recNos.subSequence(0, 1).toString())-1);
							m_strEffDateErrorMsg = "Please enter a date  not greater than event month for record number: "+recNos.subSequence(0, recNos.length()-1);
							RequestContext.getCurrentInstance().update("maintainEventCostFormId:errorEffDateDialog_modal");
							RequestContext.getCurrentInstance().execute("PF('errorEffDateDialog').show();");
							return;
						} 
						
						
						
						StringBuilder rowNos = new StringBuilder();
						if(m_lReviewEventCostChgList!=null){
							for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
								if(!validateCostChanges(costChangesDVO)){
									rowNos.append(m_lReviewEventCostChgList.indexOf(costChangesDVO)+1 +",");
								}
							}
						}
						
						if(rowNos.length() != 0){
							selectedReviewEventCostChanges = m_lReviewEventCostChgList.get(Integer.parseInt(rowNos.subSequence(0, 1).toString())-1);
							m_strOkErrorMsg = "Code Reason, Cost Change Amount and Effective Date are mandatory fields. Mandatory fields missing for record number: "+rowNos.subSequence(0, rowNos.length()-1);
							RequestContext.getCurrentInstance().update("maintainEventCostFormId:errorDialog_modal");
							RequestContext.getCurrentInstance().execute("PF('errorDialog').show();");
							return;
						} 
						
						//Commented the following code for future use
						
						RequestDVO requestDVO = instantiateRequestDVO();
						EventPartCostDVO eventPartCostDVO =  new EventPartCostDVO();
						eventPartCostDVO.setM_strEventName(selectedReviewPartCost.getM_strEventName());
						eventPartCostDVO.setM_bigEventRev(selectedReviewPartCost.getM_bigEventRev());
						requestDVO.setM_abstractDVO(eventPartCostDVO);
						//TODO- Changes to be moved after UC 9 is moved 
						//Un-comment this code once 'Load Budget Event' use case is moved to production
						
					
						
						//Remove below code after above code is uncommented
						m_strOkConfirmationMsg = "Are you sure you want to update this record ?";
						RequestContext.getCurrentInstance().update("maintainEventCostFormId:confirmOkDialogMPCE");
						RequestContext.getCurrentInstance().execute("PF('confirmOkDialogMPCE').show();");
					}
					else {
						
						m_strOkConfirmationMsg = "Are you sure you want to update this record ?";
						RequestContext.getCurrentInstance().update("maintainEventCostFormId:confirmOkDialog_modal");
						RequestContext.getCurrentInstance().execute("PF('confirmOkDialog').show();");
					}
				}
				else{
					RequestContext.getCurrentInstance().execute("PF('confirmOkDialog').hide();");
				}
			}
		}
		
		catch (Exception e) {
			handleSystemException(e, null);
		}
	}
	
	public String cancelReviewPage(){
		logger.info("Entering EventProcessingBackingBean - cancelReviewPage");
		String returnPage="maintaineventcost";
		if(null != m_strParentPage && !m_strParentPage.isEmpty() && m_strParentPage.equalsIgnoreCase("maintainEventPart") ){
				clearManagedBeansFromSession("eventPartBackingBean");
				EventPartBackingBean eventPartBean = (EventPartBackingBean) getSessionObject("eventPartBackingBean");
				eventPartBean.fetchEventPartDetails(false);
				returnPage = "maintainEventPart";
		} 
		try {
			findNow();
		} catch (ApplicationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		logger.info("Exiting EventProcessingBackingBean - cancelReviewPage");
		return returnPage+"?faces-redirect=true";
		
	}
	
	public void onSupplierNoChange(){
		try {
			if(null == m_strSupplierNumber || m_strSupplierNumber.trim().isEmpty()){
				m_strSupplierName = "";
			} else {
				if((m_strEventName==null||(m_strEventName!=null&&m_strEventName.trim().isEmpty()))&&
						m_strDummyEventName!=null && !m_strDummyEventName.trim().isEmpty()){
					eventValueChange(null);
				}
				m_strSupplierName = eventProcessingService.getSupplier(m_strSupplierNumber.trim());
				//This Code is commented as for Payment Currency should not be cleared off in any case
				
			}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}
	}
	
	private boolean validateEventPartCostReview(EventPartCostDVO selectedReviewPartCost) {
		boolean isvalid = true;		
		if(null == selectedReviewPartCost.getM_strBaseCost() || selectedReviewPartCost.getM_strBaseCost().equals("")){
			isvalid = false;
			addMessage(FacesMessage.SEVERITY_WARN, "Base Cost must be entered" , null, null);
		} 
		else if (null != selectedReviewPartCost.getM_strBaseCost()){
			boolean result = Utility.isSignedDecimalNumber(selectedReviewPartCost.getM_strBaseCost());
			if(!result){
				isvalid = false;
				addMessage(FacesMessage.SEVERITY_WARN, "Base Cost is invalid" , null, null);
			}
		}
		  else if(null == selectedReviewPartCost.getM_strPmtCurrency() || selectedReviewPartCost.getM_strPmtCurrency().equals("")){
			isvalid = false;
			addMessage(FacesMessage.SEVERITY_WARN, "Currency Code must be entered" , null, null);
		}
		return isvalid;
	}
	
	private boolean validateEventPartCostReviewTest() {
		boolean isvalid = true;
		
		String clientId = "maintainEventCostFormId:messages";
		
		if(selectedReviewPartCost.getM_strItemEventCode().equals("MPCE") || selectedReviewPartCost.getM_strItemEventCode().equals("NMCE")){
			
			if(!Utility.isStringNullOrEmpty(m_strBaseCost)){
				boolean result = Utility.isDecimalNumber(m_strBaseCost);
				if(!result){
					isvalid = false;
					addMessage(FacesMessage.SEVERITY_WARN, "Process Base Cost is invalid" , null, clientId);
				}
			 }
			
			if(!Utility.isStringNullOrEmpty(m_strProcAdjmtAmt)){
				boolean result = Utility.isSignedDecimalNumber(m_strProcAdjmtAmt);
				if(!result){
					isvalid = false;
					addMessage(FacesMessage.SEVERITY_WARN, "Process Adjustment Amount is invalid" , null, clientId);
				}
			}
			
			//Commenting this code as currently Purchase cost related fields are not editable
			
			if(null == m_strPmtCurrCode || m_strPmtCurrCode.equals("")){
				isvalid = false;
				addMessage(FacesMessage.SEVERITY_WARN, "Currency Code must be entered" , null, clientId);
			}
			
			
			logger.debug("\n"+m_lReviewEventCostChgList);
			
			
			int len = 0;
			List<String> formatList = new ArrayList<String>();
			if(null != selectedReviewEventCostChanges && null != selectedReviewEventCostChanges.getM_strNewQuoteDate()){
				len = selectedReviewEventCostChanges.getM_strNewQuoteDate().length();
				if(len <= 5){
					formatList.add("MM-dd");
					formatList.add("MM/dd");
					formatList.add("dd-MM");
					formatList.add("dd/MM");
				} else {
					formatList.add("MM-dd-yy");
					formatList.add("MM/dd/yy");
					formatList.add("yy-MM-dd");
					formatList.add("yy/MM/dd");
					formatList.add("MM-dd-yyyy");
					formatList.add("MM/dd/yyyy");
					formatList.add("dd-MM-yyyy");
					formatList.add("dd/MM/yyyy");
					formatList.add("yyyy-MM-dd");
					formatList.add("yyyy/MM/dd");
				}
			}
			if(len != 0){
				String checknull = Utility.getReqdDate(selectedReviewEventCostChanges.getM_strNewQuoteDate() , formatList , false);
				if(checknull == "") {
					checknull = null;
					isvalid = false;
					addMessage(FacesMessage.SEVERITY_WARN, "Effective Date is invalid", null, clientId);
				}
			}
			
			
			if(null != selectedReviewEventCostChanges) {
				if(!selectedReviewEventCostChanges.isM_boolIsValidAmtFlag()){
						isvalid = false;
						addMessage(FacesMessage.SEVERITY_WARN, "Cost Changes Amount is invalid" , null, clientId);
				}
				selectedReviewEventCostChanges.setM_boolIsValidAmtFlag(true);
			}
			
			if(!Utility.isStringNullOrEmpty(m_strPartQuoteProcess)){
				boolean result = Utility.isSignedDecimalNumber(m_strPartQuoteProcess);
				if(!result){
					isvalid = false;
					addMessage(FacesMessage.SEVERITY_WARN, "Quote System Part Cost is invalid" , null, clientId);
				}
			}
		}
		
		if(selectedReviewPartCost.getM_strItemEventCode().equals("BUCE")){
			if(null == selectedReviewPartCost.getM_strPmtCurrency() || selectedReviewPartCost.getM_strPmtCurrency().equals("")){
				isvalid = false;
				addMessage(FacesMessage.SEVERITY_WARN, "Currency Code must be entered" , null, clientId);
			}
			else if(null == selectedReviewPartCost.getM_strBaseCost() || selectedReviewPartCost.getM_strBaseCost().equals("")){
				isvalid = false;
				addMessage(FacesMessage.SEVERITY_WARN, "Base Cost must be entered" , null, clientId);
			} 
			else if (null != selectedReviewPartCost.getM_strBaseCost()){
				boolean result = Utility.isSignedDecimalNumber(selectedReviewPartCost.getM_strBaseCost());
				if(!result){
					isvalid = false;
					addMessage(FacesMessage.SEVERITY_WARN, "Base Cost is invalid" , null, clientId);
				}
			}
		}
		
		if("E2CE".equals(selectedReviewPartCost.getM_strItemEventCode())){
			if(!Utility.isStringNullOrEmpty(m_strE2AdjmtAmt)){
				boolean result = Utility.isSignedDecimalNumber(m_strE2AdjmtAmt);
				if(!result){
					isvalid = false;
					addMessage(FacesMessage.SEVERITY_WARN, "Adjustment NM CSS E2 Cost is invalid" , null, clientId);
				}
			}
			logger.debug("\n"+m_lReviewEventCostChgList);
			
			int len = 0;
			List<String> formatList = new ArrayList<String>();
			if(null != selectedReviewEventCostChanges && null != selectedReviewEventCostChanges.getM_strNewQuoteDate()){
				len = selectedReviewEventCostChanges.getM_strNewQuoteDate().length();
				if(len <= 5){
					formatList.add("MM-dd");
					formatList.add("MM/dd");
					formatList.add("dd-MM");
					formatList.add("dd/MM");
				} else {
					formatList.add("MM-dd-yy");
					formatList.add("MM/dd/yy");
					formatList.add("yy-MM-dd");
					formatList.add("yy/MM/dd");
					formatList.add("MM-dd-yyyy");
					formatList.add("MM/dd/yyyy");
					formatList.add("dd-MM-yyyy");
					formatList.add("dd/MM/yyyy");
					formatList.add("yyyy-MM-dd");
					formatList.add("yyyy/MM/dd");
				}
			}
			if(len != 0){
				String checknull = Utility.getReqdDate(selectedReviewEventCostChanges.getM_strNewQuoteDate() , formatList , false);
				if(checknull == "") {
					checknull = null;
					isvalid = false;
					addMessage(FacesMessage.SEVERITY_WARN, "Effective Date is invalid", null, clientId);
				}
			}
			
			if(!Utility.isStringNullOrEmpty(m_strMonthlyEndCost)){
				boolean result = Utility.isSignedDecimalNumber(m_strMonthlyEndCost);
				if(!result){
					isvalid = false;
					addMessage(FacesMessage.SEVERITY_WARN, "Monthly MPC End Cost is invalid" , null, clientId);
				}
			}
		}
		 
		return isvalid;
	}
	
	// method is called when Ok button is pressed from Review Cost Changes screen
	public void reviewCostChangesOk() throws ApplicationException {
		logger.debug("\n Entered reviewCostChangesOk ");
		logger.debug("\nCostChanges Data Size: " + m_hmpSelectedReviewCostChangeDetails.size());
		logger.debug("\n PMT Curr code: "+m_strPmtCurrCode);
		
		ResponseDVO responseDVO = null;
		EventPartCostDVO eventPartCostDVO = new EventPartCostDVO();
		
		RequestDVO requestDVO = instantiateRequestDVO();
				
		logger.debug("\n Base Cost value:  "+selectedReviewPartCost.getM_strBaseCost());
		logger.debug("\n ISO Currency value:  "+selectedReviewPartCost.getM_strPmtCurrency());
		logger.debug("\n RPT Currency value:  "+selectedReviewPartCost.getM_strRptCurr());//ISO Currency Code
		logger.debug("\n Event Name value:  "+selectedReviewPartCost.getM_strEventName());
		logger.debug("\n Event Rev value:  "+selectedReviewPartCost.getM_bigEventRev());
		logger.debug("\n Part Number value:  "+selectedReviewPartCost.getM_strPartNo());
		logger.debug("\n Part Color value:  "+selectedReviewPartCost.getM_strPartColor());
		logger.debug("\n Supplier No value:  "+selectedReviewPartCost.getM_nSupplierNumber());
		logger.debug("\n Plant Loc value:  "+selectedReviewPartCost.getM_strPlantLoc());
		
		//MPCE
		logger.debug("\n Beginning Drawing Cost value:  "+m_strBeDrwCostReview);
		logger.debug("\n Adjustment Amount value:  "+m_strAdjAmtReview);
		logger.debug("\n Quote System Part Cost value:  "+selectedReviewPartCost.getM_strPartQuoteProcess());//PQPC cost Amount
		String cmsCode = selectedReviewPartCost.getM_strItemEventCode();
		selectedReviewPartCost.setM_strProcBaseCostComments(m_strProcBaseCostComments);
		if(cmsCode.equals("BUCE")){
			selectedReviewPartCost.getM_strPmtCurrency();
		}
		if(cmsCode.equals("MPCE") || cmsCode.equals("NMCE")){
			selectedReviewPartCost.setM_strPmtCurrency(m_strPmtCurrCode);
			
			//Process base cost
			if("".equals(m_strBaseCost)){
				
				//Uncomment Above line and remove below line when USD-JPY changes are reverted back
				m_strBaseCost = Utility.convertBlankToDecimalZero(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")?m_strBaseCostInYen:m_strBaseCost);
			}
			
			//Uncomment Above line and remove below line when USD-JPY changes are reverted back
			selectedReviewPartCost.setM_strBaseCost(Utility.convertBlankToDecimalZero(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")?m_strBaseCostInYen:m_strBaseCost));
			
			//Process base cost in yen
			if("".equals(m_strBaseCostInYen)){
				m_strBaseCostInYen = Utility.convertBlankToDecimalZero(m_strBaseCostInYen);
			}
			selectedReviewPartCost.setM_strProcessBaseCostInYen(m_strBaseCostInYen);
			//Process Adjustment Amount
			if("".equals(m_strAdjAmtReview)){
				
				//Uncomment Above line and remove below line when USD-JPY changes are reverted back
				m_strAdjAmtReview = Utility.convertBlankToDecimalZero(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")?m_strProcAdjmtAmtInYen:m_strAdjAmtReview);
			}
			//selectedReviewPartCost.setM_strAdjAmtReview(m_strAdjAmtReview);//Process Adjustment Review
			//Uncomment Above line and remove below line when USD-JPY changes are reverted back
			selectedReviewPartCost.setM_strAdjAmtReview(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")?m_strProcAdjmtAmtInYen:m_strAdjAmtReview);//Process Adjustment Review
			
			//Process Adjusted Amount 
			if("".equals(m_strProcAdjustedAmt)){
				
				//Uncomment Above line and remove below line when USD-JPY changes are reverted back
				m_strProcAdjustedAmt = Utility.convertBlankToDecimalZero(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")?m_strProcAdjustedAmtInYen:m_strProcAdjustedAmt);
			}
			
			//Uncomment Above line and remove below line when USD-JPY changes are reverted back
			selectedReviewPartCost.setM_strProcessAdjustedAmt(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")?m_strProcAdjustedAmtInYen:m_strProcAdjustedAmt);
			
			
			//Process Adjustment Amount in Yen
			if("".equals(m_strProcAdjmtAmtInYen)){
				m_strProcAdjmtAmtInYen = Utility.convertBlankToDecimalZero(m_strProcAdjmtAmtInYen);
			}
			selectedReviewPartCost.setM_strAdjAmtReviewInYen(m_strProcAdjmtAmtInYen);
			 
			//selectedReviewPartCost.setM_strAcCommentText(m_strAdjAmtCommentReview);//Adjustment Comment
			//process cost field
			String value = getFacesContext().getExternalContext().getRequestParameterMap().get("maintainEventCostFormId:processCostFieldHidden");
			
			logger.debug("\n Quote System Part Cost value:  "+m_strPartQuoteProcess);//PQPC cost Amount
			if("".equals(m_strPartQuoteProcess)){
				
				//Uncomment Above line and remove below line when USD-JPY changes are reverted back
				m_strPartQuoteProcess = Utility.convertBlankToDecimalZero(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")?m_strPartQuoteProcessInYen:m_strPartQuoteProcess);
			}
			
			//Uncomment Above line and remove below line when USD-JPY changes are reverted back
			selectedReviewPartCost.setM_strPartQuoteProcess(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")?m_strPartQuoteProcessInYen:m_strPartQuoteProcess);
			
			if("".equals(m_strPartQuoteProcessInYen)){
				m_strPartQuoteProcessInYen = Utility.convertBlankToDecimalZero(m_strPartQuoteProcessInYen);
			}
			selectedReviewPartCost.setM_strPartQuoteProcessInYen(m_strPartQuoteProcessInYen);
			
			logger.debug("\n TBA value : "+ selectedReviewPartCost.getM_strTBACost()); //TBA cost
		}
		
		if("E2CE".equals(cmsCode)){

			selectedReviewPartCost.setM_strPmtCurrency(m_strPmtCurrCode);
			
			//E2 base cost
			if("".equals(m_strBaseCost)){
				m_strBaseCost = Utility.convertBlankToDecimalZero(m_strBaseCost);
			}
			selectedReviewPartCost.setM_strE2Cost(Utility.convertBlankToDecimalZero(m_strBaseCost));
			
			//E2 base cost in yen
			if("".equals(m_strBaseCostInYen)){
				m_strBaseCostInYen = Utility.convertBlankToDecimalZero(m_strBaseCostInYen);
			}
			selectedReviewPartCost.setM_strE2CostInYen(m_strBaseCostInYen);
			
			//Adjustment Amount
			if("".equals(m_strE2AdjmtAmt)){
				m_strE2AdjmtAmt = Utility.convertBlankToDecimalZero(m_strE2AdjmtAmt);
			}
			selectedReviewPartCost.setM_strAdjAmtReview(m_strE2AdjmtAmt);//Adjustment Review
			
			if("".equals(m_strE2AdjmtAmtInYen)){
				m_strE2AdjmtAmtInYen = Utility.convertBlankToDecimalZero(m_strE2AdjmtAmtInYen);
			}
			selectedReviewPartCost.setM_strAdjAmtReviewInYen(m_strE2AdjmtAmtInYen);//Adjustment Amount in Yen
			
			if("".equals(m_strMonthlyEndCost)){
				m_strMonthlyEndCost = Utility.convertBlankToDecimalZero(m_strMonthlyEndCost);
			}
			selectedReviewPartCost.setM_strPartQuoteProcess(m_strMonthlyEndCost);
			
			if("".equals(m_strMonthlyEndCostInYen)){
				m_strMonthlyEndCostInYen = Utility.convertBlankToDecimalZero(m_strMonthlyEndCostInYen);
			}
			selectedReviewPartCost.setM_strPartQuoteProcessInYen(m_strMonthlyEndCostInYen);
		}
		
		HashMap hashMap = new HashMap();
		HashMapDVO hashMapDVO = new HashMapDVO();
		hashMap.put(ApplicationConstantsIF.HMAP_KEY.REVIEW_COST_CHANGES_DT, m_lReviewEventCostChgList);
		if("MPCE".equals(cmsCode) || "NMCE".equals(cmsCode))
			hashMap.put(ApplicationConstantsIF.HMAP_KEY.REVIEW_PURCHASE_COST_CHANGES_DT, m_lReviewEventCostChgList);
		hashMap.put(ApplicationConstantsIF.HMAP_KEY.SELECTED_EVENT_PART_COST_DVO, selectedReviewPartCost);
		hashMapDVO.setM_hmpMap(hashMap);
		
		requestDVO.setM_abstractDVO(hashMapDVO);
		
		try{

				boolean n_Status = eventProcessingService.updateReviewCostChangesData(requestDVO);
				DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);
			//update below status code later
			if(n_Status){
				m_lReviewEventPurCostChgList = new ArrayList<ReviewEventCostChangesDVO>();
				m_lReviewEventPurCostChgList.addAll(m_lReviewEventCostChgList);
				for(ReviewEventCostChangesDVO reviewEventCostChangesDVO : m_lReviewEventPurCostChgList){
					reviewEventCostChangesDVO.setM_bIsPurCodeEditable(false);
					reviewEventCostChangesDVO.setM_bIsPurReasonEditable(false);
					reviewEventCostChangesDVO.setM_bIsPurEffDateEditable(false);
					reviewEventCostChangesDVO.setM_bIsPurCommentsEditable(false);
					reviewEventCostChangesDVO.setM_bIsAmtEditable(false);
					reviewEventCostChangesDVO.setM_bShowComments(true);
				}
				
				populateCostChangesGrid(selectedReviewPartCost);
				if(m_lReviewEventPurCostChgList!=null && m_lReviewEventPurCostChgList.size()>0){
					selectedReviewEventPurCostChanges = m_lReviewEventPurCostChgList.get(0);
				}
				
        		RequestContext.getCurrentInstance().update("maintainEventReviewCostFormId:reviewCostChanges, MaintainEventCostFormId:eventPartCost, maintainEventCostFormId:reviewCostChangesFieldsPanel,maintainEventCostFormId:analyzeField, maintainEventCostFormId:analyzeFieldHidden");
        		
        			if(null != action && action.equalsIgnoreCase("Ok")){
        				if(null != m_strParentPage && !m_strParentPage.isEmpty() && m_strParentPage.equalsIgnoreCase("maintainEventPart") ){
        					clearManagedBeansFromSession("eventPartBackingBean");
        					EventPartBackingBean eventPartBean = (EventPartBackingBean) getSessionObject("eventPartBackingBean");
        					eventPartBean.fetchEventPartDetails(false);
        				} else {
        					findNow();
	        				FacesContext.getCurrentInstance().getExternalContext().redirect("maintaineventcost.xhtml");
        				}
        			}if(null != action && action.equalsIgnoreCase("apply")){
        				if(cmsCode.equals("BUCE")){
        					selectedReviewPartCost.setM_strRptCurr(selectedReviewPartCost.getM_strPmtCurrency());
            				RequestContext.getCurrentInstance().update("maintainEventReviewCostFormId:reviewCostChanges");
        				}else if("MPCE".equals(cmsCode) || "NMCE".equals(cmsCode)){
        					selectedReviewPartCost.setM_strRptCurr(m_strPmtCurrCode);
            				
        					//Uncomment Above line and remove below line when USD-JPY changes are reverted back   
        					BigDecimal b_AdjAmt = new BigDecimal(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")?m_strProcAdjmtAmtInYen:m_strAdjAmtReview);
            				if(null != m_lReviewEventCostChgList){
            					//Uncomment Above line and remove below line when USD-JPY changes are reverted back
            					BigDecimal b_adjBegDrwCst = new BigDecimal(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")?m_strProcAdjustedAmtInYen:m_strProcAdjustedAmt);
            					BigDecimal b_calcCostChange = new BigDecimal(0);
            					
            					//Process Calculations
            					if(!costChangeFlag){
            						for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
            							//Uncomment Above line and remove if-else block when USD-JPY changes are reverted back
            							//For Japan Suppliers costChangesDVO.getM_bigCostChangeAmt() contains value in 'YEN'. Inorder to convert it into USD done the below change
            							if(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")&&!selectedReviewPartCost.getM_strPmtCurrency().equalsIgnoreCase("JPY")){
            								if(exRate.compareTo(new BigDecimal(0))!=0){
            									b_calcCostChange = b_calcCostChange.add(new BigDecimal(df.format(exRate!=null && fobRate!=null && !Utility.isStringNullOrEmpty(costChangesDVO.getM_bigCostChangeAmt().toString()) ?  costChangesDVO.getM_bigCostChangeAmt().multiply(fobRate).divide(exRate, 4, RoundingMode.DOWN) : 0)));
            								}
            							}else{
            									b_calcCostChange = b_calcCostChange.add(costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
            							}
            							
            							logger.debug(b_calcCostChange);
            						}
            					}
            					selectedReviewPartCost.setM_strNewProcessCost(df.format(b_calcCostChange.add(b_adjBegDrwCst)));
            					m_strProcessEndCost = selectedReviewPartCost.getM_strNewProcessCost();
            					
            					//Uncomment Above line and remove below line when USD-JPY changes are reverted back
            					m_strNewProcessCost = df.format(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")?(b_calcCostChange.add(b_adjBegDrwCst)).multiply(fobRate).divide(exRate, 4, RoundingMode.DOWN):b_calcCostChange.add(b_adjBegDrwCst));
            					
            					Double d_calcCostChange = b_calcCostChange.doubleValue();
            					selectedReviewPartCost.setM_strCurrMnthCstChng(df.format(d_calcCostChange));
            					
            					BigDecimal b_NewProcessCost = new BigDecimal(selectedReviewPartCost.getM_strNewProcessCost());
            					BigDecimal b_SubNewProCost = b_NewProcessCost.subtract(b_AdjAmt);
            					Double d_NewProcessCost = b_SubNewProCost.doubleValue();
            					selectedReviewPartCost.setM_strNewCost(df.format(d_NewProcessCost));
            					
            					BigDecimal b_TBAUp = new BigDecimal(selectedReviewPartCost.getM_strNewCost()).subtract(new BigDecimal(selectedReviewPartCost.getM_strPartQuoteProcess()));
                				selectedReviewPartCost.setM_strTBACost(b_TBAUp.toString());
            					
            					
                				//Uncomment Above line and remove below line when USD-JPY changes are reverted back
                				BigDecimal b_TBAd = selectedReviewPartCost.getM_nSupplierNumber().contains("JN")?new BigDecimal(selectedReviewPartCost.getM_strNewProcessCost()).multiply(fobRate).divide(exRate, 4, RoundingMode.DOWN).subtract(new BigDecimal(m_strPartQuoteProcess)):new BigDecimal(selectedReviewPartCost.getM_strNewProcessCost()).subtract(new BigDecimal(m_strPartQuoteProcess));
            					Double d_TBAd = b_TBAd.doubleValue();
            					selectedReviewPartCost.setM_strTBA(df.format(d_TBAd));
            					m_strProcessTba = selectedReviewPartCost.getM_strTBA();
                				
            					//Purchase calculations
            					b_calcCostChange = new BigDecimal(0);
            					
            					b_adjBegDrwCst = m_strPurAdjustedAmt!=null ? new BigDecimal(m_strPurAdjustedAmt) : new BigDecimal(0);
            					b_AdjAmt = m_strPurAdjmtAmt!=null ? new BigDecimal(m_strPurAdjmtAmt) : new BigDecimal(0);
            					for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventPurCostChgList){
            						
            							b_calcCostChange = b_calcCostChange.add(costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
            							
        							logger.debug(b_calcCostChange);
        						}
            					selectedReviewPartCost.setM_strNewPurchaseBaseCost(df.format(b_calcCostChange.add(b_adjBegDrwCst)));//PCCs + Adjusted BC
            					m_strPurchaseEndCost = selectedReviewPartCost.getM_strNewPurchaseBaseCost();
            					m_strNewPurchaseCost = df.format(b_calcCostChange.add(b_adjBegDrwCst));
            					
            					d_calcCostChange = b_calcCostChange.doubleValue();
            					selectedReviewPartCost.setM_strCurrMnthPurCostChng(df.format(d_calcCostChange));
            					
            					b_NewProcessCost = selectedReviewPartCost.getM_strNewPurchaseBaseCost()!=null ? new BigDecimal(selectedReviewPartCost.getM_strNewPurchaseBaseCost()) : new BigDecimal(0);
            					b_SubNewProCost = b_NewProcessCost.subtract(b_AdjAmt);
            					d_NewProcessCost = b_SubNewProCost.doubleValue();
            					selectedReviewPartCost.setM_strPurchaseEndCost(df.format(d_NewProcessCost));
                				
            					b_TBAUp = new BigDecimal(selectedReviewPartCost.getM_strPurchaseEndCost()).subtract(new BigDecimal(selectedReviewPartCost.getM_strPartQuotePurchase()));
                				selectedReviewPartCost.setM_strPurchaseTba(b_TBAUp.toString());
            					
            					b_TBAd = new BigDecimal(selectedReviewPartCost.getM_strNewPurchaseBaseCost()).subtract(new BigDecimal(selectedReviewPartCost.getM_strPartQuotePurchase()));
            					d_TBAd = b_TBAd.doubleValue();
            					m_strPurchaseTba = df.format(d_TBAd);
            					
            					
            					if(m_bIsJapanPart){
	                				m_strProcEndCostInYen = defaultCost;
	                				if(fobRate.compareTo(new BigDecimal(0))!=0)
	                					m_strProcEndCostInYen = df.format(exRate!=null && fobRate!=null && !Utility.isStringNullOrEmpty(m_strNewProcessCost) ?  new BigDecimal(m_strNewProcessCost).multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0);
	                				selectedReviewPartCost.setM_strProcessEndCostInYen(m_strProcEndCostInYen);
	                				
	                				m_strPurEndCostInYen = defaultCost;
	                				if(fobRate.compareTo(new BigDecimal(0))!=0)
	                					m_strPurEndCostInYen = df.format(exRate!=null && fobRate!=null && !Utility.isStringNullOrEmpty(m_strNewPurchaseCost) ?  new BigDecimal(m_strNewPurchaseCost).multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0);
	                				selectedReviewPartCost.setM_strPurchaseEndCostInYen(m_strPurEndCostInYen);
	                				
	                				
	                				BigDecimal pqpc = new BigDecimal(selectedReviewPartCost.getM_strPartQuoteProcess());
	                				m_strPartQuoteProcessInYen = defaultCost;
	                				if(fobRate.compareTo(new BigDecimal(0))!=0){
	                					
	                					//Uncomment Above line and remove below if-else code when USD-JPY changes are reverted back   
	                					if(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")){
	                						m_strPartQuoteProcessInYen=selectedReviewPartCost.getM_strPartQuoteProcess();
	                					}else{
	                						m_strPartQuoteProcessInYen = df.format(exRate!=null && fobRate!=null && pqpc!=null ?  pqpc.multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0);
	                					}
	                				}
	                				selectedReviewPartCost.setM_strPartQuoteProcessInYen(m_strPartQuoteProcessInYen);
	                				
	                				pqpc = new BigDecimal(selectedReviewPartCost.getM_strPartQuotePurchase());
	                				m_strPartQuotePurInYen = defaultCost;
	                				if(fobRate.compareTo(new BigDecimal(0))!=0)
	                					m_strPartQuotePurInYen = df.format(exRate!=null && fobRate!=null && pqpc!=null ?  pqpc.multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0);
	                				selectedReviewPartCost.setM_strPartQuotePurchaseInYen(m_strPartQuotePurInYen);
	                				
	                				BigDecimal pqpcInYen = !Utility.isStringNullOrEmpty(m_strPartQuoteProcessInYen) ? new BigDecimal(m_strPartQuoteProcessInYen) : defaultDeciValue;
	                				m_strProcTbaInYen = df.format(!Utility.isStringNullOrEmpty(m_strProcEndCostInYen) ? new BigDecimal(m_strProcEndCostInYen).subtract(pqpcInYen) : defaultDeciValue.subtract(pqpcInYen));
	                				
	                				BigDecimal purPqpcInYen = !Utility.isStringNullOrEmpty(m_strPartQuotePurInYen) ? new BigDecimal(m_strPartQuotePurInYen) : defaultDeciValue;
	                				m_strPurTbaInYen = df.format(!Utility.isStringNullOrEmpty(m_strPurEndCostInYen) ? new BigDecimal(m_strPurEndCostInYen).subtract(purPqpcInYen) : defaultDeciValue.subtract(purPqpcInYen));
	                			}
            				}
            				getEventCostDetails(false);
            				RequestContext.getCurrentInstance().update("maintainEventCostFormId:reviewCostChangesFieldsPanel");
            				RequestContext.getCurrentInstance().update("maintainEventCostFormId:reviewCostChanges");
            				RequestContext.getCurrentInstance().update("maintainEventCostFormId:processCostField");
            				RequestContext.getCurrentInstance().update("maintainEventCostFormId:processCostFieldHidden");
            				RequestContext.getCurrentInstance().update("maintainEventCostFormId:costChangesGrid");
        				}
        				else if("E2CE".equals(cmsCode)){

        					selectedReviewPartCost.setM_strRptCurr(m_strPmtCurrCode);
            				
            				BigDecimal b_AdjAmt = new BigDecimal(m_strE2AdjmtAmt);
            				if(null != m_lReviewEventCostChgList){
            					BigDecimal b_adjBegDrwCst = new BigDecimal(m_strE2AdjustedAmt);
            					BigDecimal b_adjBegDrwCstYen = new BigDecimal(m_strE2AdjustedAmtInYen);
            					BigDecimal b_currCstChngs = new BigDecimal(0);
            					BigDecimal b_currCstChngsYen = new BigDecimal(0);
            					
            					selectedReviewPartCost.setM_strE2Cost(m_strBaseCost);
            					selectedReviewPartCost.setM_strMonthlyEndCost(m_strMonthlyEndCost);
            					
            					// Calculations
            					for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
            						
            							b_currCstChngs = b_currCstChngs.add(costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
            							b_currCstChngsYen = b_currCstChngsYen.add(costChangesDVO.getM_bigCostChangeAmtInYen() != null ? costChangesDVO.getM_bigCostChangeAmtInYen() : new BigDecimal(0.0000));
            						
            					}
            					selectedReviewPartCost.setM_strCurrMnthCstChng(df.format(b_currCstChngs.doubleValue()));
            					selectedReviewPartCost.setM_strCurrMnthCstChngInYen(df.format(b_currCstChngsYen.doubleValue()));
            					
            					selectedReviewPartCost.setM_strNewE2Cost(b_currCstChngs.add(b_adjBegDrwCst).toString());
            					selectedReviewPartCost.setM_strNewE2CostInYen(b_currCstChngsYen.add(b_adjBegDrwCstYen).toString());
            					
            					BigDecimal b_NewE2Cost = new BigDecimal(selectedReviewPartCost.getM_strNewE2Cost());
            					BigDecimal b_SubNewE2Cost = b_NewE2Cost.subtract(b_AdjAmt);
            					Double d_NewE2Cost = b_SubNewE2Cost.doubleValue();
            					selectedReviewPartCost.setM_strE2Cost(df.format(d_NewE2Cost));
            					
            					BigDecimal b_adjustedE2Cost = new BigDecimal(selectedReviewPartCost.getM_strE2Cost()).add(new BigDecimal(selectedReviewPartCost.getM_strCurrMnthCstChng()));
                				selectedReviewPartCost.setM_strAdjustedE2Cost(b_adjustedE2Cost.toString());
            					
            					BigDecimal b_TBAUp = new BigDecimal(selectedReviewPartCost.getM_strAdjustedE2Cost()).subtract(new BigDecimal(selectedReviewPartCost.getM_strMonthlyEndCost()));
                				selectedReviewPartCost.setM_strTBACost(b_TBAUp.toString());
            					
            					BigDecimal b_TBAd = new BigDecimal(selectedReviewPartCost.getM_strNewE2Cost()).subtract(!Utility.isStringNullOrEmpty(m_strMonthlyEndCost) ? new BigDecimal(m_strMonthlyEndCost) : new BigDecimal(0));
            					Double d_TBAd = b_TBAd.doubleValue();
            					m_strE2Tba = df.format(d_TBAd.doubleValue());
                				
            					
            					
            					if(m_bIsJapanPart){
	                				m_strNewE2CostInYen = defaultCost;
	                				if(fobRate.compareTo(new BigDecimal(0))!=0)
	                					m_strNewE2CostInYen = df.format(exRate!=null && fobRate!=null ?  new BigDecimal(selectedReviewPartCost.getM_strNewE2Cost()).multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0);
	                				selectedReviewPartCost.setM_strNewE2CostInYen(m_strNewE2CostInYen);
	                				
	                				String e2CostYen = defaultCost;
	                				if(fobRate.compareTo(new BigDecimal(0))!=0)
	                					e2CostYen = df.format(exRate!=null && fobRate!=null ?  new BigDecimal(selectedReviewPartCost.getM_strE2Cost()).multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0);
	                				selectedReviewPartCost.setM_strE2CostInYen(e2CostYen);
	                				
	                				BigDecimal pqpc = new BigDecimal(selectedReviewPartCost.getM_strMonthlyEndCost());
	                				m_strMonthlyEndCostInYen = defaultCost;
	                				if(fobRate.compareTo(new BigDecimal(0))!=0)
	                					m_strMonthlyEndCostInYen = df.format(exRate!=null && fobRate!=null && pqpc!=null ?  pqpc.multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0);
	                				selectedReviewPartCost.setM_strMonthlyEndCostInYen(m_strMonthlyEndCostInYen);
	                				
	                				BigDecimal tba = new BigDecimal(m_strE2Tba);
	                				m_strE2TbaInYen = defaultCost;
	                				if(fobRate.compareTo(new BigDecimal(0))!=0)
	                					m_strE2TbaInYen = df.format(exRate!=null && fobRate!=null && tba!=null ?  tba.multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0);
            					}
            				}
            				getEventCostDetails(false);
            				RequestContext.getCurrentInstance().update("maintainEventCostFormId:reviewCostChangesFieldsPanelE2ce");
            				RequestContext.getCurrentInstance().update("maintainEventReviewCostFormId:reviewCostChanges");
            				RequestContext.getCurrentInstance().update("maintainEventCostFormId:costChangesGridE2ce");
        				}
        			}
				
        	}
			else {
				if("MPCE".equals(cmsCode) || "NMCE".equals(cmsCode))
					addMessage(FacesMessage.SEVERITY_ERROR, "Unable to update costs for Actual Event", "", "maintainEventCostFormId:messages");
				else 
					addMessage(FacesMessage.SEVERITY_ERROR, "Unable to update costs", "", "maintainEventCostFormId:messages");
			}
		}catch(ApplicationException applicationException){
			handleApplicationException(applicationException);
		}
		catch (Exception e) {
			handleSystemException(e, null);
		}
		
		logger.debug("\n Exited reviewCostChangesOk ");
	}
	
	private boolean validateEventPartCostSearch(EventPartCostFindDVO eventPartCostFindDVO) {
		logger.info("\n Check Event Name Point 3:validateEventPartCostSearch");
		boolean isvalid = false;
		if(null != eventPartCostFindDVO.getM_strEventName() && !eventPartCostFindDVO.getM_strEventName().trim().isEmpty() ){
			if((null == eventPartCostFindDVO.getM_strProcGroup() || eventPartCostFindDVO.getM_strProcGroup().trim().isEmpty())
					&& (null == eventPartCostFindDVO.getM_strDesignSect() || eventPartCostFindDVO.getM_strDesignSect().trim().isEmpty())
					&& (null == eventPartCostFindDVO.getM_SupplierNumber()|| eventPartCostFindDVO.getM_SupplierNumber().trim().isEmpty())
					&& (null == eventPartCostFindDVO.getM_strPartNo()|| eventPartCostFindDVO.getM_strPartNo().trim().isEmpty())){
				addMessage(FacesMessage.SEVERITY_WARN, "Procurement Group, Part Section, Supplier Number or Part Number must be entered" , null, null);
			} else {
				isvalid = true;
			}
		} else {
			logger.info("\n Check Event Name Point 4:Event Name="+eventPartCostFindDVO.getM_strEventName());
			logger.info("\n Check Dummy Event Name Point 4: Dummy Event Name="+m_strDummyEventName);
			addMessage(FacesMessage.SEVERITY_WARN, "Event Name is required" , null, null);
		}
		return isvalid;
	
	}
	
	
	
	/*
	 * This method is called when Find Now button is clicked
	 * Takes the input parameters from the search criteria
	 * Returns data grid based on the business condition 
	 */
	public void findNow() throws ApplicationException
	{
		logger.debug("Entering EventProcessingBackingBean.findNow()");
		logger.info("Check Event Name Point 1");
		HashMap<String , String> filterValueMap = new HashMap<String, String>();
		
		resetDataGrid("MaintainEventCostFormId:eventPartCost");
		RequestDVO requestDVO = instantiateRequestDVO();
		
		logger.info("Event Cost Event Name Before Find ="+m_strEventName);
		logger.info("Event Cost Dummy Event Name Before Find ="+m_strDummyEventName);
		if((m_strEventName==null||(m_strEventName!=null&&m_strEventName.trim().isEmpty()))&&
				m_strDummyEventName!=null && !m_strDummyEventName.trim().isEmpty()){
			eventValueChange(null);
		}
		logger.info("Event Cost Event Name After Find ="+m_strEventName);
		logger.info("Event Cost Dummy Event Name After Find ="+m_strDummyEventName);
		ResponseDVO responseDVO = null;
		EventPartCostFindDVO eventPartCostFindDVO = new EventPartCostFindDVO();
		eventPartCostFindDVO.setM_strCmsItemCode(m_strItemEventCode);
		eventPartCostFindDVO.setM_strEventName(m_strEventName);
		eventPartCostFindDVO.setM_bigEventRev(m_bigEventRevision);
		eventPartCostFindDVO.setM_strEventDesc(m_strEventDesc);
		eventPartCostFindDVO.setM_strPartNo(m_strPartNo);
		eventPartCostFindDVO.setM_SupplierNumber(m_strSupplierNumber);
		eventPartCostFindDVO.setM_strPlantLoc(m_strPlantCode);
		eventPartCostFindDVO.setM_strPaymentCurrency(m_strPmtCurrCodeForSearch);
		eventPartCostFindDVO.setM_strProcGroup(m_strProcGrp);
		eventPartCostFindDVO.setM_strDesignSect(m_strDesignSec);
		eventPartCostFindDVO.setM_strCarryExclusive(m_strCarryExc);
		eventPartCostFindDVO.setM_strCostCategory(m_strCostCategory);
		eventPartCostFindDVO.setM_strPartColor(m_strPartColor);
		eventPartCostFindDVO.setM_strPartLevel(!Utility.isStringNullOrEmpty(m_strPartLevel) ? m_strPartLevel : "");
		eventPartCostFindDVO.setM_bSupply(m_bSupply ? "Y" : "");
				
		requestDVO.setM_abstractDVO(eventPartCostFindDVO);
		
		setFilterValues(filterValueMap, eventPartCostFindDVO);
		setSessionFilterValues(ApplicationConstantsIF.SESSIONKEY.SESSION_FILTER_PARAM_EVENT_PROCESSING , filterValueMap);
		logger.info("Check Event Name Point 2");
		try{
			if(validateEventPartCostSearch(eventPartCostFindDVO)){
				responseDVO = eventProcessingService.searchEventPartCost(requestDVO);
			}
		
		}catch(ApplicationException applicationException){
			handleApplicationException(applicationException);
		}
		
		if(responseDVO != null){
			if("MPCE".equalsIgnoreCase(m_strItemEventCode) || "NMCE".equalsIgnoreCase(m_strItemEventCode))
				m_strCostColHeader = "Process Base Cost";
			ListDVO listDVO = (ListDVO)responseDVO.getM_abstractDVO();
			m_leventPartCostList = (List<EventPartCostDVO>)listDVO.getList();
			
			for (EventPartCostDVO eventPartCostListData : m_leventPartCostList) {
				m_Sp506 = eventPartCostListData.isM_bSp506();
				m_Sp615 = eventPartCostListData.isM_bSp615();
				m_Sp617 = eventPartCostListData.isM_bSp617();
			}
			m_hmpSelectedEventPartCostDetails = new HashMap<String,EventPartCostDVO>();
			if(null != m_leventPartCostList && m_leventPartCostList.size() > 0){
				checkEventFreezeConditions();
				//selectedEventPartCost = m_leventPartCostList.get(0);
				if(selectedReviewPartCost != null) {
					selectedEventPartCost = selectedReviewPartCost;
				} else {
					selectedEventPartCost = m_leventPartCostList.get(0);
				}
				logger.debug("Setting selectedEventPartCost: " + selectedEventPartCost.getM_strPartNo());
			}
		}
		RequestContext.getCurrentInstance().update("MaintainEventCostFormId:eventCostDetails");
		RequestContext.getCurrentInstance().update("MaintainEventCostFormId:eventCostApply");
		RequestContext.getCurrentInstance().update("MaintainEventCostFormId:buttonpanels");
		
		 
		logger.debug("Exiting EventProcessingBackingBean.findNow()");
		
	}
	
	private void checkEventFreezeConditions(){
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		EventDVO eventDVO = new EventDVO();
		ArrayList<String> activityCodeList = new ArrayList<String>();
		eventDVO.setM_strEventName(m_strEventName);
		eventDVO.setM_nEventRevision(Integer.parseInt(String.valueOf(m_bigEventRevision)));
		requestDVO.setM_abstractDVO(eventDVO);
		UserInfoDVO userInfoDVO = getM_userInfoDVO();
		
		try {
			responseDVO = eventProcessingService.getEventSecurityCode(requestDVO);
			activityCodeList = (ArrayList<String>)((ListDVO)responseDVO.getM_abstractDVO()).getList();
			m_bGBEntireEvt = false;
			m_bGBBaseCost = false;
			for (String activityCode : activityCodeList) {
				if("EE".equals(activityCode)){
					m_bGBEntireEvt = true;
				}else if("BC".equals(activityCode)){
					m_bGBBaseCost = true;
				}else if("DC".equals(activityCode)){
					m_bGBDrawingCost = true;
				}
			}
			if("MPCE".equals(m_strItemEventCode) || "NMCE".equals(m_strItemEventCode)){
				if(m_bGBEntireEvt){
					m_bEditableDatatable = false;
					m_bEnabledOkApplyBtn = false;
					m_bEditableFields = false;
				} else if(m_bGBBaseCost || m_bGBDrawingCost){
					m_bEditableDatatable = false;
					m_bEnabledOkApplyBtn = true;
					m_bEditableFields = false;
				}
				else{
					m_bEditableDatatable = true;
					m_bEnabledOkApplyBtn = true;
					m_bEditableFields = true;
				}
				////CPT-1665 start - Read only for NM staffs
				if (userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.NM_COST_STAFF.value) || 
						userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.MEX_NM_STAFF.value) ){
					m_bEditableDatatable = false;
					m_bEditableFields = false;
					m_bEnabledOkApplyBtn = false;
				} //CPT-1665 end
				m_bDetailsEnabled = true;
				m_bApplyVisibleFlag = false;
			}else if("NMCE".equals(m_strItemEventCode)){
				if(m_bGBEntireEvt || m_bGBBaseCost){
					m_bApplyEnabled = false;
					m_bEditableDatatable = false;
				}else{
					m_bApplyEnabled = true;
					m_bEditableDatatable = true;
				}
				//CPT-1665 start - Read only for NM staffs
				if (userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.NM_COST_STAFF.value) || 
						userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.MEX_NM_STAFF.value) ){
					m_bEditableDatatable = false;
					m_bEditableFields = false;
					m_bEnabledOkApplyBtn = false;
				} //CPT-1665 end
				m_bApplyVisibleFlag = true;
				
			}else if("BUCE".equals(m_strItemEventCode)){
				if(m_bGBEntireEvt || m_bGBBaseCost){
					m_bApplyEnabled = false;
					m_bDetailsEnabled = false;
					m_bEditableDatatable = false;
					m_bEnabledOkApplyBtn = false;
				}else{
					m_bApplyEnabled = true;
					m_bDetailsEnabled = true;
					m_bEditableDatatable = true;
					m_bEnabledOkApplyBtn = true;
				}
				//CPT-1665 start - Read only for NM staffs
				if (userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.NM_COST_STAFF.value) || 
						userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.MEX_NM_STAFF.value) ){
					m_bApplyEnabled = false;
					m_bEditableDatatable = false;
					m_bEditableFields = false;
					m_bEnabledOkApplyBtn = false;
					m_bDetailsEnabled = false;
				}//CPT-1665 end
				m_bApplyVisibleFlag = true;
			}if("E2CE".equals(m_strItemEventCode)){
				if(m_bGBEntireEvt){
					m_bEditableDatatable = false;
					m_bEnabledOkApplyBtn = false;
					m_bEditableFields = false;
				} 
				else{
					m_bEditableDatatable = true;
					m_bEnabledOkApplyBtn = true;
					m_bEditableFields = true;
				}
				//CPT-1665 start - Read only for NM staffs
				if (userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.NM_COST_STAFF.value) || 
						userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.MEX_NM_STAFF.value) ){
					m_bEditableDatatable = false;
					m_bEditableFields = false;
					m_bEnabledOkApplyBtn = false;
				} //CPT-1665 end
				m_bDetailsEnabled = true;
				m_bApplyVisibleFlag = false;
			}
			RequestContext.getCurrentInstance().update("MaintainEventCostFormId:eventCostDetails");
			RequestContext.getCurrentInstance().update("MaintainEventCostFormId:eventCostApply");

		} catch (ApplicationException applicationException) {
			handleApplicationException(applicationException);
		}
	}
	
	public void getDblSelectStatus(){
		logger.debug("Details Button :"+ m_bDetailsEnabled);
		if(m_bDetailsEnabled){
			getEventCostDetails(true);
		}
	}
	
	
	public void sortListner(String currentScreen , String sortedList){
		if(null != sortedList){
			if(sortedList.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PART_COST_LIST)){
				if(null != m_leventPartCostList && !m_leventPartCostList.isEmpty()) {
					if(null != currentScreen && currentScreen.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PART_COST_DETAILS)){
						selectedEventPartCost = m_leventPartCostList.get(0);
					} else if(null != currentScreen && currentScreen.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PART_COST_DETAILS_INFO)){
						selectedReviewPartCost = m_leventPartCostList.get(0);
					}
				}
			} else if(sortedList.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PROD_VOL_LIST)){
				if(null != m_leventPrdVolList && !m_leventPrdVolList.isEmpty()){
					selectedEventPrdVol = m_leventPrdVolList.get(0);
				}
			} else if(sortedList.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PART_COST_CHANGES)){
				if(null != m_lReviewEventCostChgList && !m_lReviewEventCostChgList.isEmpty()){
					selectedReviewEventCostChanges = m_lReviewEventCostChgList.get(0);
				}
				
				if(null != m_lReviewEventPurCostChgList && !m_lReviewEventPurCostChgList.isEmpty()){
					selectedReviewEventPurCostChanges = m_lReviewEventPurCostChgList.get(0);
				}
			}
		}
	}
	
	
	public boolean validateProdVolumeSearch(EventProdVolFindDVO eventProdVolFindDVO){
		boolean isvalid = true;
		
		if(null == eventProdVolFindDVO.getM_strEventName() || eventProdVolFindDVO.getM_strEventName().equals("")){
			isvalid = false;
			addMessage(FacesMessage.SEVERITY_WARN, "Event Name must be selected" , null, null);
		}
		
		
		return isvalid;
	}
	
	public void eventProdVolFindNow() throws ApplicationException{
		logger.debug("\n Entering EventProcessingBackingBean.eventProdVolFindNow()");
		
		resetDataGrid("EventProductionVolumeSearchFormId:eventProdVol");
		RequestDVO requestDVO = instantiateRequestDVO();
		ResponseDVO responseDVO = null;
		EventProdVolFindDVO eventProdVolFindDVO = new EventProdVolFindDVO();
		
		eventProdVolFindDVO.setM_strEventName(m_strEventNamePrdVol);
		eventProdVolFindDVO.setM_bigEventRev(m_bigEventRevision);
		eventProdVolFindDVO.setM_strPlantLoc(m_strPlantLocPrdVol);
		eventProdVolFindDVO.setM_strModel(m_strModelPrdVol);
		eventProdVolFindDVO.setM_strType(m_strTypePrdVol);
		eventProdVolFindDVO.setM_strOption(m_strOptionPrdVol);
		eventProdVolFindDVO.setM_strPrdVolRadio(m_strPrdVolRadio);
		eventProdVolFindDVO.setM_intPrdVolMnthRadio(m_nPrdVolMnthRadio);
		
		requestDVO.setM_abstractDVO(eventProdVolFindDVO);
		
		try{
			if(validateProdVolumeSearch(eventProdVolFindDVO)){
				responseDVO = eventProcessingService.getEventProdVolCostGrid(requestDVO);
				ListDVO listDVO = (ListDVO)responseDVO.getM_abstractDVO();
				m_leventPrdVolList = (List<EventProdVolDVO>)listDVO.getList();
				m_hmpSelectedPrdVolDetails = new HashMap<String,EventProdVolDVO>();
				if(null != m_leventPrdVolList && m_leventPrdVolList.size() > 0){
					selectedEventPrdVol = m_leventPrdVolList.get(0);
				}
				for(EventProdVolDVO ePrVl : m_leventPrdVolList){
					m_Mnth12 = ePrVl.isM_Mnth12();
					m_Mnth15 = ePrVl.isM_Mnth15();
					rowKeyPrdVol = ePrVl.getM_intRowKeyId();
				}
				m_bEventProdApplyBtn = true;
				RequestContext.getCurrentInstance().update("EventProductionVolumeSearchFormId:assetFindNow");
				
			}
			}catch(ApplicationException applicationException){
				handleApplicationException(applicationException);
			}
		
		
		logger.debug("\n Exiting EventProcessingBackingBean.eventProdVolFindNow()");
	}
	public void onEventPartCostEdit() throws ApplicationException{
		logger.debug("\n Entering EventProcessingBackingBean.onEventPartCostEdit()");
		
		logger.debug("CMS item code : "+m_strItemEventCode);
		logger.debug("event name : "+m_strEventName);
		logger.debug("event rev:"+m_bigEventRevision);
		int m_strStatus = 0;
		RequestDVO requestDVO = instantiateRequestDVO();
		ResponseDVO responseDVO = null;
		AbstractDVO absDVO = new AbstractDVO();
		StringBuffer errorRecords = new StringBuffer();
		
		HashMap hashMap = new HashMap();
		HashMapDVO hashMapDVO = new HashMapDVO();
		hashMap.put(ApplicationConstantsIF.HMAP_KEY.EVENT_PART_COST_DETAILS, m_hmpSelectedEventPartCostDetails);
		hashMap.put(ApplicationConstantsIF.HMAP_KEY.EVENT_PART_COST_ITEMCODE, selectedEventPartCost.getM_strItemEventCode());
		hashMapDVO.setM_hmpMap(hashMap);
		requestDVO.setM_abstractDVO(hashMapDVO);
		try{
			m_strStatus = eventProcessingService.updateEventPartCostData(requestDVO);
			m_bApplyEnabled = false;
			RequestContext.getCurrentInstance().update("MaintainEventCostFormId:eventCostApply");
			RequestContext.getCurrentInstance().update("MaintainEventCostFormId:eventPartCost");
        	if(m_strStatus == -1){
        		RequestContext.getCurrentInstance().execute("alert('Cannot update value')");
        	}
        	if(m_strStatus == 100){
        		RequestContext.getCurrentInstance().execute("alert('No data found')");
        	}
			}catch(ApplicationException applicationException){
				handleApplicationException(applicationException);
			}
			RequestContext.getCurrentInstance().update("EventProductionVolumeSearchFormId:eventProdVol_data");
	}
	
	public void onEventPartCostCellEdit(CellEditEvent event) {
		String oldValue = (String)event.getOldValue();
		String newValue = (String)event.getNewValue();
		
		if(oldValue!=newValue){
			String strEditedRowKeyId = null;
			if(m_leventPartCostList.get(event.getRowIndex()).getM_strEditedRowKeyId()!=null){
				strEditedRowKeyId = m_leventPartCostList.get(event.getRowIndex()).getM_strEditedRowKeyId();
			}else{
				strEditedRowKeyId = String.valueOf(event.getRowIndex());
			}
			m_hmpSelectedEventPartCostDetails.put(strEditedRowKeyId, m_leventPartCostList.get(event.getRowIndex()));
			m_leventPartCostList.get(event.getRowIndex()).setM_strEditedRowKeyId(String.valueOf(event.getRowIndex()));
			m_bApplyEnabled = true;
		}
		
	}
	
		
	public void onEventProdVolCellEdit(CellEditEvent event) {
		BigDecimal oldValue = (BigDecimal)event.getOldValue();
		BigDecimal newValue = (BigDecimal)event.getNewValue();
		
		if(oldValue!=newValue){
			String strEditedRowKeyId = null;
			if(m_leventPrdVolList.get(event.getRowIndex()).getM_strEditedRowKeyId()!=null){
				strEditedRowKeyId = m_leventPrdVolList.get(event.getRowIndex()).getM_strEditedRowKeyId();
			}else{
				strEditedRowKeyId = String.valueOf(event.getRowIndex());
			}
			m_hmpSelectedPrdVolDetails.put(strEditedRowKeyId, m_leventPrdVolList.get(event.getRowIndex()));
			m_leventPrdVolList.get(event.getRowIndex()).setM_strEditedRowKeyId(String.valueOf(event.getRowIndex()));
			m_leventPrdVolList.get(event.getRowIndex()).setM_bigTotal(calculateTotal(m_leventPrdVolList.get(event.getRowIndex())));
			
			RequestContext.getCurrentInstance().update("EventProductionVolumeSearchFormId:eventProdVol:"+event.getRowIndex()+":totalId");
			m_bEventProdApplyBtn = false;
			RequestContext.getCurrentInstance().update("EventProductionVolumeSearchFormId:assetFindNow");
		}
		
	}
	private BigDecimal calculateTotal(EventProdVolDVO eventPrdVolDVO){
		BigDecimal jan = eventPrdVolDVO.getM_bigJan() == null?new BigDecimal(0): eventPrdVolDVO.getM_bigJan();
	    BigDecimal feb = eventPrdVolDVO.getM_bigFeb() == null?new BigDecimal(0): eventPrdVolDVO.getM_bigFeb();
	    BigDecimal mar = eventPrdVolDVO.getM_bigMar() == null?new BigDecimal(0): eventPrdVolDVO.getM_bigMar();
		BigDecimal apr = eventPrdVolDVO.getM_bigApr();
		BigDecimal may = eventPrdVolDVO.getM_bigMay();
		BigDecimal jun = eventPrdVolDVO.getM_bigJun();
		BigDecimal jul = eventPrdVolDVO.getM_bigJul();
		BigDecimal aug = eventPrdVolDVO.getM_bigAug();
		BigDecimal sep = eventPrdVolDVO.getM_bigSep();
		BigDecimal oct = eventPrdVolDVO.getM_bigOct();
		BigDecimal nov = eventPrdVolDVO.getM_bigNov();
		BigDecimal dec = eventPrdVolDVO.getM_bigDec();
		BigDecimal njan = eventPrdVolDVO.getM_bigNjan();
		BigDecimal nfeb = eventPrdVolDVO.getM_bigNfeb();
		BigDecimal nmar = eventPrdVolDVO.getM_bigNmar();
		
		return jan.add(feb.add(mar.add(apr.add(may.add(jun.add(jul.add(aug.add(sep.add(oct.add(nov.add(dec.add(njan.add(nfeb.add(nmar))))))))))))));
	}
	
	public boolean validatePlantLoc(EventProdVolDVO evntPrdVolInDVO){
		boolean isvalid = true;
		if(null == evntPrdVolInDVO.getM_strPlantLoc() || evntPrdVolInDVO.getM_strPlantLoc().equals("")){
			isvalid = false;
			addMessage(FacesMessage.SEVERITY_WARN, "Target Plant Location must be selected" , null, null);
		}
		return isvalid;
	}
	
	
	public void onEventProdVolRowEdit() throws ApplicationException{
		logger.debug("\n Entering EventProcessingBackingBean.onEventProdVolRowEdit()");
		RequestDVO requestDVO = instantiateRequestDVO();
		int m_strStatus = 0;
		
		EventProdVolDVO evntPrdVolInDVO = new EventProdVolDVO();
		
		evntPrdVolInDVO.setM_strEventName(m_strEventNamePrdVol);
		evntPrdVolInDVO.setN_bigEventRev(m_bigEventRevision);
		//Rev is set in BO
		evntPrdVolInDVO.setM_strPlantLoc(m_strPlantLocPrdVol);
		evntPrdVolInDVO.setM_strPrdVolRadio(m_strPrdVolRadio);
		BigDecimal n_bigModelYr = new BigDecimal(0);
		evntPrdVolInDVO.setN_bigModelYear(n_bigModelYr);
		HashMap hashMap = new HashMap();
		HashMapDVO hashMapDVO = new HashMapDVO();
		hashMap.put(ApplicationConstantsIF.HMAP_KEY.EVENT_PROD_VOL_DETAILS, m_hmpSelectedPrdVolDetails);
		hashMap.put(ApplicationConstantsIF.HMAP_KEY.EVENT_PROD_VOL_DVO, evntPrdVolInDVO);
		hashMapDVO.setM_hmpMap(hashMap);
		
		
		requestDVO.setM_abstractDVO(hashMapDVO);	
		
		try{
			if(validatePlantLoc(evntPrdVolInDVO)){
				m_strStatus = eventProcessingService.updateEventProdVolCost(requestDVO);
				if(m_strStatus == 0){
	        		RequestContext.getCurrentInstance().update("EventProductionVolumeSearchFormId:eventProdVol_data");
	        		m_bEventProdApplyBtn = true;
	        	}
	        	if(m_strStatus == -1){
	        		m_bEventProdApplyBtn = false;
	        		addMessage(FacesMessage.SEVERITY_WARN, "Cannot update value" , null, null);
	        		
	        	}
	        	if(m_strStatus == 100){
	        		addMessage(FacesMessage.SEVERITY_WARN, "No data found" , null, null);
	        	}
	        	
				RequestContext.getCurrentInstance().update("EventProductionVolumeSearchFormId:assetFindNow");
			}
		}catch(ApplicationException applicationException){
				handleApplicationException(applicationException);
			}
			RequestContext.getCurrentInstance().update("EventProductionVolumeSearchFormId:eventProdVol_data");
		logger.debug("\n Exiting EventProcessingBackingBean.onEventProdVolRowEdit()");
	}
	
	
	public void clearEventPartCost(){
		resetForm();
		clearSessionFilterValues(ApplicationConstantsIF.SESSIONKEY.SESSION_FILTER_PARAM_EVENT_PROCESSING);
	}
	
	/*
	 * This method is called when Reset button is clicked
	 * This will clear all the form input
	 */
	public void resetForm(){
		//Event production volume
		m_strDummyEventNamePrdVol = null;
		m_strEventNamePrdVol = null;
		m_strEventDesc = null;
		m_strPlantLocPrdVol = null;
		m_strModelPrdVol = null;
		m_strTypePrdVol = null;
		m_strOptionPrdVol = null;
		m_leventPrdVolList = null;
		
		//Event part cost
		m_strDesignSec = null;
		m_strEventName = null;
		m_strDummyEventName = null;
		m_strPmtCurrCode = null;
		m_strEventDesc = null;
		m_strProcGrp = null;
		m_strPartNo = null;
		m_strPartColor = null;
		m_strCarryExc = null;
		m_strSupplierNumber = null;
		m_strCostCategory = null;
		m_strPlantCode = null;
		m_leventPartCostList = null;
		m_bApplyVisibleFlag = true;
		m_bApplyEnabled = true;
		m_bDetailsEnabled = true;
		m_strSupplierName = null;
		
		m_Sp506 = false;
		m_Sp615 = false;
		m_Sp617 = false;
		
		m_bEditableDatatable = false;
		m_strCostColHeader = "Base Cost";
		m_bDisableLevelSupply = false;
		exRate = new BigDecimal(1);
		fobRate = new BigDecimal(1);
		
		m_strPmtCurrCodeForSearch = ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_CURRENCY;
		isOldEvent = false;
		
		m_strQuoteComment = "";
		m_strQuoteNo = "";
	}
	
	private void populateDropDown() {
		ResponseDVO responseDVO = null;
		RequestDVO requestDVO =  new RequestDVO();
		try {
			responseDVO = eventProcessingService.populateDropDown();
		} catch (ApplicationException e) {
			// TODO Auto-generated catch block

		}
		hashMapDVO = (HashMapDVO) responseDVO.getM_abstractDVO();
		hMap = hashMapDVO.getM_hmpMap();
		ArrayList arlEventNamesList = (ArrayList) hMap
				.get(ApplicationConstantsIF.HMAP_KEY.EVENT_NAME);
		ArrayList arlHamPlantList = (ArrayList) hMap
				.get(ApplicationConstantsIF.HMAP_KEY.HAM_PLANT);
		ArrayList arlProcGrpList = (ArrayList) hMap
				.get(ApplicationConstantsIF.HMAP_KEY.PROC_GRP);
		ArrayList arlPaymentCurrList = (ArrayList) hMap
		.get(ApplicationConstantsIF.HMAP_KEY.PAYMENT_CURR);
		ArrayList arlDesignSectList = (ArrayList) hMap
		.get(ApplicationConstantsIF.HMAP_KEY.DESIGN_SECT);
		ArrayList arlCarryExclusiveList = (ArrayList) hMap
		.get(ApplicationConstantsIF.HMAP_KEY.CARRY_EXCLUSIVE);
		ArrayList arlCostCategoryList = (ArrayList) hMap
		.get(ApplicationConstantsIF.HMAP_KEY.COST_CATEGORY);
		
		m_hmpEventName = Utility.convertArrayListToSelectItem(arlEventNamesList,
				"EVENT");
		m_hmpPlantCode = Utility.convertArrayListToSelectItem(
				arlHamPlantList, "DISPLAY_CODE");
		m_hmpProcGrp = Utility.convertArrayListToSelectItem(arlProcGrpList,
				"DISPLAY_CODE");
		List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
		AbstractDVO abstractDVO = new AbstractDVO();
		//Dropdown object for event stage code
		DropdownDVO obj = null;
		
		
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.PAYMENT_CURR_DROPDOWN,
				  EventProcessingSQLIF.PAYMENT_CURR_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_DESC_TEXT_COLUMN,null);

		  inList.add(obj);
		  abstractDVO.setObject(inList);
			requestDVO.setM_abstractDVO(abstractDVO);
		  try {
				responseDVO = eventProcessingService.populateDropdown(requestDVO);
			} catch (ApplicationException e) {
				// TODO Auto-generated catch block

			}
		LinkedHashMap<String,LinkedHashMap<Object,Object>> outMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
		m_hmpPaymentCurr = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.PAYMENT_CURR_DROPDOWN);
		
		m_hmpDesignSection = Utility.convertArrayListToSelectItem(arlDesignSectList,
		"DISPLAY_CODE");
		m_hmpCarryExclusive = Utility.convertArrayListToSelectItem(arlCarryExclusiveList,
		"DISPLAY_CODE");
		m_hmpCostCategory = Utility.convertArrayListToSelectItem(arlCostCategoryList,
		"DISPLAY_CODE");
	}
	
	private void populateNewDropDown() {
		ResponseDVO responseDVO = null;
		RequestDVO requestDVO =  new RequestDVO();
		List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
		AbstractDVO abstractDVO = new AbstractDVO();
		//Dropdown object for event stage code
		DropdownDVO obj = null;
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.EVENT_NAME_DROPDOWN,
				  EventProcessingSQLIF.EVENT_NAME_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.EVENT_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.EVENT_COLUMN,null,true);

		inList.add(obj);

		abstractDVO.setObject(inList);
		requestDVO.setM_abstractDVO(abstractDVO);
		
		try {
			responseDVO = eventProcessingService.populateDropdown(requestDVO);
		} catch (ApplicationException e) {
			// TODO Auto-generated catch block

		}
		LinkedHashMap<String,LinkedHashMap<Object,Object>> outMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
		m_hmpEventNme = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_NAME_DROPDOWN);
		
		m_hmpEvntNme = (LinkedHashMap)m_hmpEventNme.get(ApplicationConstantsIF.APP_CONSTANTS.DROPDOWN_MAP );
		logger.debug("Event Name Map is : "+m_hmpEvntNme.size());
		
		m_hmpItemCostCode = (LinkedHashMap) m_hmpEventName.get(ApplicationConstantsIF.APP_CONSTANTS.ADDITIONAL_DETAIL_MAP);
		logger.debug("Item Code Map is : "+m_hmpItemCostCode.size());
		
	}
	
	
	public void onKeyUp(){
		m_bEventProdApplyBtn = false;
		m_bApplyEnabled = true;
		RequestContext.getCurrentInstance().update("EventProductionVolumeSearchFormId:assetFindNow");
		RequestContext.getCurrentInstance().update("MaintainEventCostFormId:eventCostApply");
	}
	
	
	
	private void populateEventNameProdVolDropDown() {
		ResponseDVO responseDVO = null;
		RequestDVO requestDVO =  new RequestDVO();
		List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
		AbstractDVO abstractDVO = new AbstractDVO();
		DropdownDVO obj = null;

		/** May want to filter on ADMINISTRATOR/PSPADMINISTRATOR/MEXADMINISTRATOR here ??? ~ CPT846 2021-04-22  **/
		
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.EVENT_NAME_DROPDOWN,
				  EventProcessingSQLIF.EVENT_NAME_PRD_VOL_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.EVENT_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.EVENT_COLUMN,null,true);
		inList.add(obj);

		abstractDVO.setObject(inList);
		requestDVO.setM_abstractDVO(abstractDVO);
		
		try {
			responseDVO = eventProcessingService.populateDropdown(requestDVO);
		} catch (ApplicationException e) {
			// TODO Auto-generated catch block

		}
		LinkedHashMap<String,LinkedHashMap<Object,Object>> outMapValues = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
		m_hmpEventNamePrdVol = outMapValues.get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_NAME_DROPDOWN);
		
		m_hmpEvntNmePrdVolMap = (LinkedHashMap)m_hmpEventNamePrdVol.get(ApplicationConstantsIF.APP_CONSTANTS.DROPDOWN_MAP );
		logger.debug("Event Name Map is : "+m_hmpEvntNmePrdVolMap.size());
		
		m_hmpItemCostCodePrdVol = (LinkedHashMap) m_hmpEventNamePrdVol.get(ApplicationConstantsIF.APP_CONSTANTS.ADDITIONAL_DETAIL_MAP);
		logger.debug("Item Code Map is : "+m_hmpItemCostCodePrdVol.size());
		
	}
	
	
	public void eventPartSearchInit(){
		RequestDVO requestDVO = instantiateRequestDVO();
		ResponseDVO responseDVO = null;
		AbstractDVO abstractDVO = new AbstractDVO();
		List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
		LinkedHashMap<Object , Object> allDetailMap = new LinkedHashMap<Object, Object>();

		
		UserInfoDVO userInfoDVO = getM_userInfoDVO();
		Object[] eventRoleParam = null;
		String eventNameDdQuery = "";
		
		if(userInfoDVO != null){
			boolean isMPCUserRole = userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.ADMINISTRATOR.value)
			|| userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.MP_COST_STAFF.value)
			|| userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.BILLBACK_ADMIN.value);

			boolean isPSPUserRole = userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.PSPADMINISTRATOR.value)
					|| userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.HSC_BILLBACK.value)
					|| userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.HSC_MP_COST.value);

			boolean isMEXUserRole = userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.MEX_ADMIN.value)
			|| userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.MEX_MP_COST.value)
			|| userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.MEX_BILLBACK.value);
		
			if(isMPCUserRole){
				eventNameDdQuery = EventProcessingSQLIF.EVENT_NAME_DD_ALL_EVENTS + EventProcessingSQLIF.EVENT_NAME_DD_WHERE_CLAUSE_MPC_ROLES + EventProcessingSQLIF.EVENT_NAME_DD_ORDER_BY_CLAUSE;
				
				eventRoleParam = new Object[4];
				eventRoleParam[0]="%ACT";
				eventRoleParam[1]="%AUT";
				eventRoleParam[2] = "%E2%";
				eventRoleParam[3] = "%E2P";
			}
			else if(isPSPUserRole){
				eventNameDdQuery = EventProcessingSQLIF.EVENT_NAME_DD_ALL_EVENTS + EventProcessingSQLIF.EVENT_NAME_DD_WHERE_CLAUSE_PSP_ROLES + EventProcessingSQLIF.EVENT_NAME_DD_ORDER_BY_CLAUSE;
				
				eventRoleParam = new Object[3];
				eventRoleParam[0] = "%PSP";
				eventRoleParam[1] = "%E2%";
				eventRoleParam[2] = "%E2%";
			}
			else if(isMEXUserRole){
				eventNameDdQuery = EventProcessingSQLIF.EVENT_NAME_DD_ALL_EVENTS + EventProcessingSQLIF.EVENT_NAME_DD_WHERE_CLAUSE_MEX_ROLES + EventProcessingSQLIF.EVENT_NAME_DD_ORDER_BY_CLAUSE;
				
				eventRoleParam = new Object[3];
				eventRoleParam[0] = "%MEX";
				eventRoleParam[1] = "%E2%";
				eventRoleParam[2] = "%E2%";
			}			
			else {
				// CPT-846: chagned 4 -> 5 Param to include MEX, not sure what Role can actual see this?		
				eventNameDdQuery = EventProcessingSQLIF.EVENT_NAME_DD_ALL_EVENTS + EventProcessingSQLIF.EVENT_NAME_DD_WHERE_CLAUSE_OTHER_ROLES_5 +EventProcessingSQLIF.EVENT_NAME_DD_ORDER_BY_CLAUSE;
				
				eventRoleParam = new Object[5];  // CPT-846: 4-> 5
				eventRoleParam[0] = "%ACT";
				eventRoleParam[1] = "%AUT";
				eventRoleParam[2] = "%PSP";
				eventRoleParam[3] = "%E2%";
				eventRoleParam[4] = "%MEX";  // CPT-846: Added 
				 
			}
		}
		
		DropdownDVO obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.EVENT_NAME_DROPDOWN,
				  eventNameDdQuery,
				  ApplicationConstantsIF.APP_CONSTANTS.EVENT_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.EVENT_COLUMN, eventRoleParam, true);
		
		inList.add(obj);
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.PLANT_CODE_DROPDOWN,
				  EventProcessingSQLIF.HAM_PLANT_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN,null);
		inList.add(obj);
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.CURRENCY_DROPDOWN,
				  EventProcessingSQLIF.PAYMENT_CURR_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN,null);
		inList.add(obj);
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.CURRENCYR_DROPDOWN,
				  EventProcessingSQLIF.PAYMENTR_CURR_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN,null);
		inList.add(obj);
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.PROC_GROUP_DROPDOWN,
				  EventProcessingSQLIF.PROC_GRP_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN,null);
		inList.add(obj);
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.DESIGN_SEC_DROPDOWN,
				  EventProcessingSQLIF.DESIGN_SECTION_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN,null);
		inList.add(obj);
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.CARRY_EXCLUSIVE_DROPDOWN,
				  EventProcessingSQLIF.CARRY_EXCLUSIVE_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN,null);
		inList.add(obj);
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.COST_CATEGORY_DD,
				  EventProcessingSQLIF.COST_CATEGORY_PART_COST_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN,null);
		inList.add(obj);
		abstractDVO.setObject(inList);
		requestDVO.setM_abstractDVO(abstractDVO);
		try{
			responseDVO = eventProcessingService.populateDropdown(requestDVO);
			LinkedHashMap<String,LinkedHashMap<Object,Object>> outMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
			m_hmpPlantCode = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.PLANT_CODE_DROPDOWN);
			m_hmpPaymentCurr = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.CURRENCY_DROPDOWN);
			m_hmpPaymentCurrR = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.CURRENCYR_DROPDOWN);
			m_hmpProcGrp = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.PROC_GROUP_DROPDOWN);
			m_hmpDesignSection = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.DESIGN_SEC_DROPDOWN);
			m_hmpCarryExclusive = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.CARRY_EXCLUSIVE_DROPDOWN);
			m_hmpCostCategory = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.COST_CATEGORY_DD);
			allDetailMap = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_NAME_DROPDOWN);
			m_hmpEventDetail = (LinkedHashMap) allDetailMap.get(ApplicationConstantsIF.APP_CONSTANTS.ADDITIONAL_DETAIL_MAP);
			m_hmpEvntNme = (LinkedHashMap) allDetailMap.get(ApplicationConstantsIF.APP_CONSTANTS.DROPDOWN_MAP);
			m_hmpItemCostCode = (LinkedHashMap) allDetailMap.get(ApplicationConstantsIF.APP_CONSTANTS.ADDITIONAL_DETAIL_MAP);
			for(Object key : m_hmpPaymentCurr.keySet()){
				m_strRptingCurrCode = String.valueOf(key);
				m_strPmtCurrCode = String.valueOf(key);
				break;
			}
		} catch(ApplicationException appExce){
			handleApplicationException(appExce);
		}
	}
	
	public void onEventChange(){
		HashMap<String , Object> eventDetailMap = (HashMap<String, Object>) m_hmpEventDetail.get(m_strEventName);
		m_strEventParamName = (String) eventDetailMap.get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_NAME_COLUMN);
		m_strEventDesc = (String) eventDetailMap.get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_TEXT_COLUMN);
		BigDecimal eventNoDec = (BigDecimal) eventDetailMap.get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_REV_NO_COLUMN);
		
		if(!getFieldLevelSecurityOK()){
			/* TODO
			 * 1. Make columns 8 and 9 non-editable i.e Carry/Exclusive and Proc Group as non-Editab;e
			 * 2. Command buttons : Investment , Part Cost , Copy , Apply , Add New and Delete DISABLED */
		} else {
			/* TODO
			 * Make column 8 and 9 EDITABLE	
			 * If scode = "NMCE"	
			 *	Command buttons : Investment and Part Cost ENABLED
			 * else	
			 *	Command buttons : Investment and Part Cost DISABLED
			 * Command buttons : Copy , Apply , Add New , Delete and Detail ENABLED	*/
		}
	}
	
	private boolean getFieldLevelSecurityOK() {
		// TODO Auto-generated method stub
		return true;
	}
	
	public String findEventPartList(){
		RequestDVO requestDVO = instantiateRequestDVO();
		ResponseDVO responseDVO = null;
		HashMap<String , Boolean> checkFlagMap =  new HashMap<String, Boolean>();

		EventPartDVO eventPartDVO = new EventPartDVO();
		eventPartDVO.setM_strEventName(m_strEventParamName);

		eventPartDVO.setM_strProcGroup((null != m_strProcGrp ? m_strProcGrp.substring(0 , 2) : ""));
		eventPartDVO.setM_strPartSectCode((null !=m_strDesignSec? m_strDesignSec : ""));
		eventPartDVO.setM_strSupplierNo((null !=m_strSupplierNumber? m_strSupplierNumber : ""));
		eventPartDVO.setM_strPartNumber((null !=m_strPartNo? m_strPartNo : ""));
		eventPartDVO.setM_strPmtCurr((null !=m_strPmtCurrCode? m_strPmtCurrCode : ""));
		eventPartDVO.setM_strRptCurr((null !=m_strRptingCurrCode? m_strRptingCurrCode : ""));
		eventPartDVO.setM_strPlantCode((null !=m_strPlantCode? m_strPlantCode : ""));
		eventPartDVO.setM_boolViewAppsFlag(m_boolNoApp);
		eventPartDVO.setM_boolViewCostFlag(m_boolNoCost);
		
		requestDVO.setM_abstractDVO(eventPartDVO);
	    
	    try {
	    	if(validateEventPartSearch(eventPartDVO)){
	    		responseDVO = eventProcessingService.findEventPartList(requestDVO);
	    		HashMapDVO hmapDVO = (HashMapDVO) responseDVO.getM_abstractDVO();
	    		m_eventPartList = (ArrayList<EventPartDVO>) hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.EVENT_PART_LIST);
	    		checkFlagMap = (HashMap<String, Boolean>) hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.FREEZE_CHECK_FLAGS);
	    		if(null != checkFlagMap && !checkFlagMap.isEmpty()){
	    			Boolean eventFlag = checkFlagMap.get(ApplicationConstantsIF.HMAP_KEY.ENTIRE_EVENT_FLAG);
	    			//Set columns 8 and 9 non-editable
	    			//disabled buttons : Investment , Part Cost , Copy , Apply , Add New and Delete
	    			//Enabled : Details button
	    		}
	    	}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}           
		return null;
	}
	
	
	private boolean validateEventPartSearch(EventPartDVO eventPartDVO) {
		boolean isvalid = false;
		if(null != eventPartDVO.getM_strEventName() && !eventPartDVO.getM_strEventName().trim().isEmpty()){
			if((null == eventPartDVO.getM_strProcGroup() || eventPartDVO.getM_strProcGroup().trim().isEmpty())
					&& (null == eventPartDVO.getM_strPartSectCode() || eventPartDVO.getM_strPartSectCode().trim().isEmpty())
					&& (null == eventPartDVO.getM_strSupplierNo() || eventPartDVO.getM_strSupplierNo().trim().isEmpty())
					&& (null == eventPartDVO.getM_strPartNumber() || eventPartDVO.getM_strPartNumber().trim().isEmpty())){
				addMessage(FacesMessage.SEVERITY_WARN, "Procurement Group, Part Section, Supplier Number or Part Number must be entered" , null, null);
			} else {
				isvalid = true;
			}
		} else {
			addMessage(FacesMessage.SEVERITY_WARN, "Event Name is required" , null, null);
		}
		return isvalid;
	}

	public String addNewEventPart(RequestDVO requestDVO){
		EventPartDVO eventPartDVO = new EventPartDVO();
		RequestDVO requestDVO1 = new RequestDVO();
		ResponseDVO responseDVO = null;
		requestDVO1.setM_abstractDVO(eventPartDVO);
	    
	    try {
			responseDVO = eventProcessingService.addNewEventPart(requestDVO1);
		} catch (ApplicationException e) {
			// TODO Auto-generated catch block
			
		}           
	    ListDVO listDVO = (ListDVO)responseDVO.getM_abstractDVO();        
		
		return null;
	}
	
	
	public void updateEventPart(){
		boolean isSuccess = false;
		RequestDVO requestDVO = new RequestDVO();
		requestDVO.setM_abstractDVO(m_selectedPart);
	    try {
	    	if(null != m_selectedPart){
	    		isSuccess = eventProcessingService.updateEventPart(requestDVO);
	    		if(isSuccess){
	    			addMessage(FacesMessage.SEVERITY_INFO, "Updated successfully" , null, null);
	    			findEventPartList();
	    		} else {
	    			addMessage(FacesMessage.SEVERITY_ERROR, "Unable to update the record" , null, null);
	    		}
	    	} else {
	    		addMessage(FacesMessage.SEVERITY_WARN, "Please select a part to update" , null, null);
	    	}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}
	}
	
	public void deleteEventPart(){
		boolean isSuccess = false;
		RequestDVO requestDVO = instantiateRequestDVO();
		requestDVO.setM_abstractDVO(m_selectedPart);
	    try {
	    	if(null != m_selectedPart){
	    		m_selectedPart.setM_strEventName( (null != m_selectedPart.getM_strEventName()) ?
	    				m_selectedPart.getM_strEventName().trim() : "");
	    		m_selectedPart.setM_strPartNumber( (null != m_selectedPart.getM_strPartNumber()) ?
	    				m_selectedPart.getM_strPartNumber().trim() : "");
	    		m_selectedPart.setM_strPartColor( (null != m_selectedPart.getM_strPartColor()) ?
	    				m_selectedPart.getM_strPartColor().trim() : "");
	    		m_selectedPart.setM_strSupplierNo( (null != m_selectedPart.getM_strSupplierNo()) ?
	    				m_selectedPart.getM_strSupplierNo().trim() : "");
	    		isSuccess = eventProcessingService.deleteEventPart(requestDVO);
	    		if(isSuccess){
	    			addMessage(FacesMessage.SEVERITY_INFO, "Deleted successfully" , null, null);
	    			findEventPartList();
	    		} else {
	    			addMessage(FacesMessage.SEVERITY_ERROR, "Unable to delete the record" , null, null);
	    		}
	    	} else {
	    		addMessage(FacesMessage.SEVERITY_WARN, "Please select a part to delete" , null, null);
	    	}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}           
	}
	
	public void setPartCostDetailParams(EventPartCostDVO selectedCost , EventPartDVO addUpdateEventPart
            , String parentPage , List<EventPartCostDVO> arlEventPartCosts){
		selectedEventPartCost = selectedCost;
		m_selectedPart = addUpdateEventPart;
		m_strParentPage = parentPage;
		m_leventPartCostList = arlEventPartCosts;
		fetchPartCostDetails();
    }
	
	public void fetchPartCostDetails(){
    	if(null != selectedEventPartCost && null != m_selectedPart){
	    	if(null != m_selectedPart.getM_strEventType() 
	    			&& ApplicationConstantsIF.APP_CONSTANTS.BUDGET_EVENT_TYPE.equalsIgnoreCase(m_selectedPart.getM_strEventType())){
	    		m_Sp506 = true;
	    		m_Sp615 = false;
	    	} else if(null != m_selectedPart.getM_strEventType() 
	    			&& ApplicationConstantsIF.APP_CONSTANTS.MASS_PRODUCTION_EVENT_TYPE.equalsIgnoreCase(m_selectedPart.getM_strEventType())){
	    		m_Sp506 = false;
	    		m_Sp615 = true;
	    	} else if(null != m_selectedPart.getM_strEventType() 
	    			&& ApplicationConstantsIF.APP_CONSTANTS.NEW_MODEL_EVENT_TYPE.equalsIgnoreCase(m_selectedPart.getM_strEventType())){
	    		m_Sp506 = false;
	    		m_Sp615 = false;
	    	}
	    	m_bigEventRevision = BigDecimal.valueOf(m_selectedPart.getM_intRevNum());
	    	m_strEventName = m_selectedPart.getM_strEventName();
	    	m_strItemEventCode = m_selectedPart.getM_strEventType() ;
	    	selectedEventPartCost.setM_strEventName(m_strEventName);
	    	selectedEventPartCost.setM_strEventDesc(m_selectedPart.getM_strEventDesc());
	    	selectedEventPartCost.setM_bigEventRev(m_bigEventRevision);
	    	selectedEventPartCost.setM_strPmtCurrency((null != m_selectedPart.getM_strPmtCurr() 
	    			&& !ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_LABEL.equalsIgnoreCase(m_selectedPart.getM_strPmtCurr())) ? 
	    					m_selectedPart.getM_strPmtCurr() : "");
	    	selectedReviewPartCost = selectedEventPartCost;
	    	selectedReviewPartCost.setM_strItemEventCode(m_selectedPart.getM_strEventType());
	    	m_leventPartCostList = m_selectedPart.getM_arlEventPartCosts();
	    	
	    	getEventCostDetails(true);
    	}
	}
	public String cancel() {
		resetForm();
		populateRadioBtn();
		return "index?faces-redirect=true";
	}
	
	public void cancelToEventPart(String breadcrumLink) throws IOException{
		
		logger.debug("\n Entering cancelToEventPart() ");
		if(null != breadcrumLink && !breadcrumLink.isEmpty()){
			clearManagedBeansFromSession("eventPartBackingBean");
			EventPartBackingBean eventPartBean = (EventPartBackingBean) getSessionObject("eventPartBackingBean");
			if(breadcrumLink.equalsIgnoreCase("DETAILS")){
				eventPartBean.fetchEventPartDetails(false);
			} else if(breadcrumLink.equalsIgnoreCase("SEARCH")){
				eventPartBean.findEventPartList(false);
				eventPartBean.setM_addUpdateEventPart(null);
				FacesContext.getCurrentInstance().getExternalContext().redirect("searchEventParts.xhtml");
			}
		}
		logger.debug("\n Exiting cancelToEventPart() ");
	}
	
	
public void openPartLookup(Boolean preLoadedPartNumber){
		
		logger.debug("\n Entering openPartLookup() ");	

		lookupBean.clearLookupBean();
		
		lookupBean.setM_bolEventBased(true);
		
		if(m_strEventName != null &&! m_strEventName.equalsIgnoreCase(""))
			lookupBean.setM_strEventName(m_strEventName);
		
		if(m_bigEventRevision != null)
			lookupBean.setM_decRevNo(m_bigEventRevision);
		
		if(preLoadedPartNumber && m_strPartNo != null && !m_strPartNo.equalsIgnoreCase("")){
			lookupBean.setM_strPartNo(m_strPartNo);
		} else if(m_strPartNo == null || m_strPartNo.equalsIgnoreCase("")){
			lookupBean.setM_strPartNo("");
		}
		
		if(m_strPartName == null || m_strPartName.equalsIgnoreCase("")){
			lookupBean.setM_strPartName("");
		}
		lookupBean.setM_strBaseTable(ApplicationConstantsIF.APP_CONSTANTS.EVENT_APPLICATION_SEARCH_PART_SUPPLIER_SEARCH_BASE_TABLE);
		lookupBean.setM_strSrcQuery(EventProcessingSQLIF.LOOKUP_PART_EVENT_APPLICATION_SEARCH);
		lookupBean.setM_strPartNumberFieldId("MaintainEventCostFormId:partNumber");
		lookupBean.setM_partLookupList(new ArrayList<PartLookupDVO>());
		
		lookupBean.findParts();
		
		logger.debug("\n Exiting openPartLookup() ");	
	}

	public void openSupplierLookup(Boolean preLoadedSuppNumber){

		logger.debug("\n Entering openSuplierLookp() ");	
		
		lookupBean.clearLookupBean();
		
		lookupBean.setM_bolEventBased(true);
		lookupBean.setM_strEventName(m_strEventName);
		lookupBean.setM_decRevNo(m_bigEventRevision);
		
		if(preLoadedSuppNumber && m_strSupplierNumber != null && !m_strSupplierNumber.equalsIgnoreCase("")){
			lookupBean.setM_strSupplierNo(m_strSupplierNumber);
		} else if(m_strSupplierNumber == null || m_strSupplierNumber.equalsIgnoreCase("")){
			lookupBean.setM_strSupplierNo("");
		}
		
		if(m_strSupplierName == null || m_strSupplierName.equalsIgnoreCase("")){
			lookupBean.setM_strSupplierName("");
		}
		lookupBean.setM_strBaseTable(ApplicationConstantsIF.APP_CONSTANTS.EVENT_APPLICATION_SEARCH_PART_SUPPLIER_SEARCH_BASE_TABLE);
		lookupBean.setM_strSrcQuery(EventProcessingSQLIF.LOOKUP_SUPPLIER_EVENT_APPLICATION_SEARCH);
		lookupBean.setM_strSupplierNumberFieldId("MaintainEventCostFormId:supplier");
		lookupBean.setM_strSupplierNameFieldId("MaintainEventCostFormId:suppName");
		lookupBean.setM_supplierLookupList(new ArrayList<SupplierLookupDVO>());
		
		lookupBean.findSuppliers();
		
		logger.debug("\n Exiting openSuplierLookp() ");	
	}
	
	public void onCostChangeCellEdit(CellEditEvent event){
		BigDecimal oldBigValue = new BigDecimal(0);
		BigDecimal newBigValue = new BigDecimal(0);
		String oldDateValue = null;
		String newDateValue = null;
		String oldCommentValue = null;
		String newCommentValue = null;		
		
		ReviewEventCostChangesDVO costChangeDVO =(ReviewEventCostChangesDVO)((DataTable)event.getComponent()).getRowData();
		costChangeDVO.setM_boolIsEdited(true);
		
		
		
		logger.debug("\n "+costChangeUpdateValue);
		
		
		//validation check
		// validation check ends
		
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method populates Cost Change Code and Cost Change Reason drop downs
	 * @throws ApplicationException
	 */
	private void populateCostChangeDD() throws ApplicationException {
		logger.debug("\n Entering populateCostChangeDD() method ");
		ResponseDVO responseDVO = null;
		RequestDVO requestDVO =  instantiateRequestDVO();
		List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
		AbstractDVO abstractDVO = new AbstractDVO();
		
		//Dropdown object for cost change codes
		DropdownDVO obj = null;
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.COST_CHANGE_CODE_DROPDOWN,
				  EventProcessingSQLIF.COST_CHANGE_CODES,
				  ApplicationConstantsIF.APP_CONSTANTS.COST_CHANGE_CODE_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN,null,true);

		inList.add(obj);

		abstractDVO.setObject(inList);
		requestDVO.setM_abstractDVO(abstractDVO);
		
		responseDVO = eventProcessingService.populateDropdown(requestDVO);
			
		LinkedHashMap<String,LinkedHashMap<Object,Object>> outMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
		LinkedHashMap resultMap = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.COST_CHANGE_CODE_DROPDOWN);
		m_hmpCostChangeCode = (LinkedHashMap) resultMap.get(ApplicationConstantsIF.APP_CONSTANTS.DROPDOWN_MAP);
			
		LinkedHashMap<Object,Object> additionalMap = (LinkedHashMap) resultMap.get(ApplicationConstantsIF.APP_CONSTANTS.ADDITIONAL_DETAIL_MAP);
		m_hmpCostChangeCodeReason = new LinkedHashMap();
		
		m_hmpCostChangeCodeReason.put(ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE, ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE);
		for (Entry<Object, Object> entry : additionalMap.entrySet()) {
			Map inMap = (Map) entry.getValue();
			
			m_hmpCostChangeCodeReason.put(((String)inMap.get(ApplicationConstantsIF.APP_CONSTANTS.CODE_DESC_TEXT_COLUMN)).trim(), ((String)inMap.get(ApplicationConstantsIF.APP_CONSTANTS.CODE_DESC_TEXT_COLUMN)).trim());
		}
		logger.debug("\n Exiting populateCostChangeDD() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method adds row to 'Process Cost Change' table
	 */
	public void addProcessRow(){
		logger.debug("\n Entering addProcessRow() method ");
		int rowKey = m_lReviewEventCostChgList.size()==0 ? 0 : m_lReviewEventCostChgList.size();
		
		ReviewEventCostChangesDVO reviewEventCostChangesDVO = new ReviewEventCostChangesDVO();
		reviewEventCostChangesDVO.setN_rowKeyIdRev(rowKey);
		reviewEventCostChangesDVO.setM_bIsAmtEditable(true);
		reviewEventCostChangesDVO.setM_bIsProcCodeEditable(true);
		reviewEventCostChangesDVO.setM_bIsProcReasonEditable(true);
		reviewEventCostChangesDVO.setM_bIsProcEffDateEditable(true);
		reviewEventCostChangesDVO.setM_bIsProcCommentsEditable(true);
		reviewEventCostChangesDVO.setM_strNewCostChngEntry("Y");
		reviewEventCostChangesDVO.setN_rowKeyIdRev(rowKey);
		reviewEventCostChangesDVO.setM_bShowComments(true);
		m_lReviewEventCostChgList.add(reviewEventCostChangesDVO);
		
		processChangesModified = true;
		
		if(m_lReviewEventCostChgList!=null && m_lReviewEventCostChgList.size()>0)
			selectedReviewEventCostChanges = m_lReviewEventCostChgList.get(rowKey);

		logger.debug("\n Exiting addProcessRow() method ");
	}

	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method adds row to 'Purchase Cost Change' table
	 */
	public void addPurchaseRow(){
		logger.debug("\n Entering addPurchaseRow() method ");
		int rowKey = m_lReviewEventPurCostChgList.size()==0 ? 0 : m_lReviewEventPurCostChgList.size();
		
		ReviewEventCostChangesDVO reviewEventCostChangesDVO = new ReviewEventCostChangesDVO();
		reviewEventCostChangesDVO.setN_rowKeyIdRev(rowKey);
		reviewEventCostChangesDVO.setM_bIsAmtEditable(true);
		reviewEventCostChangesDVO.setM_bIsPurCodeEditable(true);
		reviewEventCostChangesDVO.setM_bIsPurReasonEditable(true);
		reviewEventCostChangesDVO.setM_bIsPurEffDateEditable(true);
		reviewEventCostChangesDVO.setM_bIsPurCommentsEditable(true);
		reviewEventCostChangesDVO.setN_rowKeyIdRev(rowKey);
		m_lReviewEventPurCostChgList.add(reviewEventCostChangesDVO);
		
		//purchaseChangesModified = true; //commented for future use
		
		if(m_lReviewEventPurCostChgList!=null && m_lReviewEventPurCostChgList.size()>0)
			selectedReviewEventPurCostChanges = m_lReviewEventPurCostChgList.get(rowKey);
		logger.debug("\n Exiting addPurchaseRow() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on change of Code from the drop down for 'Process Cost Changes'
	 * sets the Code Reason drop down to its respective value
	 */
	public void onProcessCodeChange(AjaxBehaviorEvent event){
		logger.debug("\n Entering onProcessCodeChange() method ");
		DataTable costChgTable = (DataTable) event.getComponent().getParent().getParent();
		selectedReviewEventCostChanges = (ReviewEventCostChangesDVO) costChgTable.getRowData();
		String selectedCodeReason = Utility.getMapKeyFromValue(m_hmpCostChangeCode, selectedReviewEventCostChanges.getM_strCostChangeCode());
				
		m_strOnChangeOf = "code";
		if(!Utility.isStringNullOrEmpty(selectedCodeReason)){
			selectedReviewEventCostChanges.setM_strCostChangeCode(selectedCodeReason.split("-")[0].trim());
			selectedReviewEventCostChanges.setM_strCodeDesc(selectedCodeReason.split("-")[1].trim());
		}
		else{
			selectedReviewEventCostChanges.setM_strCostChangeCode("");
			selectedReviewEventCostChanges.setM_strCodeDesc("");
		}
		
		if("MPCE".equals(selectedReviewPartCost.getM_strItemEventCode()) || "NMCE".equals(selectedReviewPartCost.getM_strItemEventCode()))
			processProcessCostChanges();
		else if("E2CE".equals(selectedReviewPartCost.getM_strItemEventCode())){
			processCostChangesE2ce();
		}
		logger.debug("\n Exiting onProcessCodeChange() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on change of Reason from the drop down for 'Process Cost Changes'
	 * sets the Code drop down to its respective value
	 */
	public void onProcessCodeReasonChange(AjaxBehaviorEvent event){
		logger.debug("\n Entering onProcessCodeChange() method ");
		DataTable costChgTable = (DataTable) event.getComponent().getParent().getParent();
		selectedReviewEventCostChanges = (ReviewEventCostChangesDVO) costChgTable.getRowData();
		
		String selectedCodeReason = selectedReviewEventCostChanges.getM_strCodeDesc();
		Set<String> keys = m_hmpCostChangeCode.keySet();
		String code = "";
		
		m_strOnChangeOf = "code";
		if(!Utility.isStringNullOrEmpty(selectedCodeReason)){
			for(String key : keys){
				if(key.contains(selectedCodeReason)){
					code = (String) m_hmpCostChangeCode.get(key);
				
					if(!Utility.isStringNullOrEmpty(code)){
						selectedReviewEventCostChanges.setM_strCostChangeCode(code);
					}
					break;
				}
			}
		}
		else{
			selectedReviewEventCostChanges.setM_strCostChangeCode("");
		}
		if("MPCE".equals(selectedReviewPartCost.getM_strItemEventCode()) || "NMCE".equals(selectedReviewPartCost.getM_strItemEventCode()))
			processProcessCostChanges();
		else if("E2CE".equals(selectedReviewPartCost.getM_strItemEventCode())){
			processCostChangesE2ce();
		}
		logger.debug("\n Exiting onProcessCodeChange() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on change of Reason from the drop down for 'Purchase Cost Changes'
	 * sets the Code drop down to its respective value
	 */
	public void onPurchaseCodeReasonChange(){
		logger.debug("\n Entering onPurchaseCodeReasonChange() method ");
		
		String selectedCodeReason = selectedReviewEventPurCostChanges.getM_strCodeDesc();
		Set<String> keys = m_hmpCostChangeCode.keySet();
		String code = "";
		
		for(String key : keys){
			if(key.contains(selectedCodeReason)){
				code = (String) m_hmpCostChangeCode.get(key);
			
				if(!Utility.isStringNullOrEmpty(code)){
					selectedReviewEventPurCostChanges.setM_strCostChangeCode(code);
				}
				break;
			}
		}
		logger.debug("\n Exiting onPurchaseCodeReasonChange() method ");
	}
	
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on change of Code from the drop down for 'Purchase Cost Changes'
	 * sets the Code Reason drop down to its respective value
	 */
	public void onPurchaseCodeChange(){
		logger.debug("\n Entering onPurchaseCodeChange() method ");
		String selectedCodeReason = Utility.getMapKeyFromValue(m_hmpCostChangeCode, selectedReviewEventPurCostChanges.getM_strCostChangeCode());
		
		if(!Utility.isStringNullOrEmpty(selectedCodeReason)){
			selectedReviewEventPurCostChanges.setM_strCodeDesc(selectedCodeReason.split("-")[1].trim());
		}
		logger.debug("\n Exiting onPurchaseCodeChange() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on change of 'Process Adjustment Amount' 
	 */
	//New argument, 'procAdjCostJn', is added so that if there is change in Japan Cost for Japan supplier, Process Cost for USD can be updated.
	public void onProcAdjAmtChange(String procAdjCostJn){
		
		logger.debug("\n Entering onProcAdjAmtChange() method ");
		
		try{
			DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);
			
			//calculate process adjusted base cost
			String baseCost = m_strBaseCost;
			BigDecimal adjustedBaseCost = null;
			if(!Utility.isStringNullOrEmpty(baseCost)){
				adjustedBaseCost = new BigDecimal(baseCost).add(!Utility.isStringNullOrEmpty(m_strAdjAmtReview) ? new BigDecimal(m_strAdjAmtReview) : new BigDecimal(0.0000));
			}
			m_strProcAdjustedAmt = adjustedBaseCost!=null ? df.format(adjustedBaseCost) : "";
			
			m_strProcAdjmtAmtInYen = Utility.isStringNullOrEmpty(procAdjCostJn)?defaultCost:procAdjCostJn;
			if(fobRate.compareTo(new BigDecimal(0))!=0){
				m_strProcAdjmtAmtInYen = Utility.isStringNullOrEmpty(procAdjCostJn)?df.format((!Utility.isStringNullOrEmpty(m_strAdjAmtReview) && exRate!=null && fobRate!=null) ?  new BigDecimal(m_strAdjAmtReview).multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0).toString():procAdjCostJn;
				selectedReviewPartCost.setM_strAdjAmtReviewInYen(m_strProcAdjmtAmtInYen);
			}
			
			//calculate process adjusted base cost in yen
			String baseCostInYen = m_strBaseCostInYen;
			BigDecimal adjustedBaseCostInYen = null;
			if(!Utility.isStringNullOrEmpty(baseCostInYen)){
				adjustedBaseCostInYen = new BigDecimal(baseCostInYen).add(!Utility.isStringNullOrEmpty(m_strProcAdjmtAmtInYen) ? new BigDecimal(m_strProcAdjmtAmtInYen) : new BigDecimal(0.0000));
			}
			m_strProcAdjustedAmtInYen = adjustedBaseCostInYen!=null ? df.format(adjustedBaseCostInYen) : "";
			
			//calculate process end cost
			String currMnthCostChng = selectedReviewPartCost.getM_strCurrMnthCstChng(); 
			BigDecimal endCost = null;
			if(adjustedBaseCost != null){
				
				//Uncomment Above line and remove below line when USD-JPY changes are reverted back
				if(m_strSupplierNoReview.contains("JN"))
					endCost = adjustedBaseCost.add(!Utility.isStringNullOrEmpty(currMnthCostChng) ? new BigDecimal(currMnthCostChng).multiply(fobRate).divide(exRate, 4, RoundingMode.DOWN) : new BigDecimal(0.0000));
				else
					endCost = adjustedBaseCost.add(!Utility.isStringNullOrEmpty(currMnthCostChng) ? new BigDecimal(currMnthCostChng) : new BigDecimal(0.0000));
			}
			m_strProcessEndCost = endCost!=null ? df.format(endCost) : "0.0000";
			selectedReviewPartCost.setM_strNewProcessCost(m_strProcessEndCost);
			m_strNewProcessCost = m_strProcessEndCost;
			
			//calculate process end cost in yen
			BigDecimal endCostInYen = null;
			String currMnthCostChngInYen = selectedReviewPartCost.getM_strCurrMnthCstChngInYen(); 
			if(adjustedBaseCostInYen != null){
				endCostInYen = adjustedBaseCostInYen.add(!Utility.isStringNullOrEmpty(currMnthCostChngInYen) ? new BigDecimal(currMnthCostChngInYen) : new BigDecimal(0.0000));
			}
			m_strProcEndCostInYen = endCostInYen!=null ? df.format(endCostInYen) : "0.0000";
			
			
			selectedReviewPartCost.setM_strProcessEndCostInYen(m_strProcEndCostInYen);
			
			//calculate process tba
			String partQuoteProcCost = m_strPartQuoteProcess;
			BigDecimal b_tba = null;
			if(endCost != null){
				b_tba = endCost.subtract(!Utility.isStringNullOrEmpty(partQuoteProcCost) ? new BigDecimal(partQuoteProcCost) : new BigDecimal(0.0000));
			}
			m_strProcessTba = b_tba!=null ? df.format(b_tba) : "0.0000";
					
			//calculate process tba in Yen
			String partQuoteProcCostInYen = m_strPartQuoteProcessInYen;
			BigDecimal b_tbaInYen = null;
			if(endCostInYen != null){
				b_tbaInYen = endCostInYen.subtract(!Utility.isStringNullOrEmpty(partQuoteProcCostInYen) ? new BigDecimal(partQuoteProcCostInYen) : new BigDecimal(0.0000));
			}
			m_strProcTbaInYen = b_tbaInYen!=null ? df.format(b_tbaInYen) : "0.0000"; 
		}
		catch (Exception e) {
			handleSystemException(e, null);
		}
		logger.debug("\n Exiting onProcAdjAmtChange() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on change of 'Process Adjustment Amount' 
	 */
	public void onProcAdjAmtChangeJn(){
		logger.debug("\n Entering onProcAdjAmtChangeJn() method ");
		
		try{
			DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);
			
			//calculate process adjusted base cost
						
			m_strAdjAmtReview = defaultCost;
			
			//Remove below line when USD-JPY changes are reverted back
			m_strProcAdjmtAmtInYen= !Utility.isStringNullOrEmpty(m_strProcAdjmtAmtInYen)?df.format(Double.parseDouble(m_strProcAdjmtAmtInYen)):defaultCost;
			if(exRate.compareTo(new BigDecimal(0))!=0 ){
				m_strAdjAmtReview = df.format((!Utility.isStringNullOrEmpty(m_strProcAdjmtAmtInYen) && exRate!=null && fobRate!=null) ?  new BigDecimal(m_strProcAdjmtAmtInYen).multiply(fobRate).divide(exRate, 4, RoundingMode.DOWN) : 0).toString();
			}
			
			onProcAdjAmtChange(m_strProcAdjmtAmtInYen);
		}
		catch (Exception e) {
			handleSystemException(e, null);
		}
		logger.debug("\n Exiting onProcAdjAmtChangeJn() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on change of 'Adjustment NM CSS E2 COST' 
	 */
	public void onE2AdjAmtChange(){
		
		logger.debug("\n Entering onE2AdjAmtChange() method ");
		
		try{
			DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);
			
			//calculate process adjusted E2 cost
			String baseCost = selectedReviewPartCost.getM_strE2Cost();
			BigDecimal adjustedBaseCost = new BigDecimal(0);
			
			baseCost = !Utility.isStringNullOrEmpty(baseCost) ? baseCost : "0";
			adjustedBaseCost = new BigDecimal(baseCost).add(!Utility.isStringNullOrEmpty(m_strE2AdjmtAmt) ? new BigDecimal(m_strE2AdjmtAmt) : new BigDecimal(0.0000));
			m_strE2AdjustedAmt = adjustedBaseCost!=null ? df.format(adjustedBaseCost) : "";
			

			
			m_strE2AdjmtAmtInYen = defaultCost;
			if(fobRate.compareTo(new BigDecimal(0))!=0){
				m_strE2AdjmtAmtInYen = df.format((!Utility.isStringNullOrEmpty(m_strE2AdjmtAmt) && exRate!=null && fobRate!=null) ?  new BigDecimal(m_strE2AdjmtAmt).multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0).toString();
			}
			
			//calculate adjusted E2 cost in yen
			String baseCostInYen = selectedReviewPartCost.getM_strE2CostInYen();
			BigDecimal adjustedBaseCostInYen = null;
			baseCostInYen = !Utility.isStringNullOrEmpty(baseCostInYen) ? baseCostInYen : "0";
			adjustedBaseCostInYen = new BigDecimal(baseCostInYen).add(!Utility.isStringNullOrEmpty(m_strE2AdjmtAmtInYen) ? new BigDecimal(m_strE2AdjmtAmtInYen) : new BigDecimal(0.0000));
			m_strE2AdjustedAmtInYen = adjustedBaseCostInYen!=null ? df.format(adjustedBaseCostInYen) : "";
			
			//calculate E2 end cost
			BigDecimal b_currCstChngs = new BigDecimal(0);
			BigDecimal b_currCstChngsYen = new BigDecimal(0);
			for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
				
					b_currCstChngs = b_currCstChngs.add(costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
					b_currCstChngsYen = b_currCstChngsYen.add(costChangesDVO.getM_bigCostChangeAmtInYen() != null ? costChangesDVO.getM_bigCostChangeAmtInYen() : new BigDecimal(0.0000));
				
			}
			BigDecimal endCost = null;
			adjustedBaseCost = adjustedBaseCost != null ? adjustedBaseCost : new BigDecimal(0);
			endCost = adjustedBaseCost.add(b_currCstChngs);
			selectedReviewPartCost.setM_strNewE2Cost(endCost!=null ? df.format(endCost) : "0.0000");
			
			//calculate E2 end cost in yen
			BigDecimal endCostInYen = null;
			
			endCostInYen = adjustedBaseCostInYen.add(b_currCstChngsYen);
			m_strNewE2CostInYen = df.format(endCostInYen);
			selectedReviewPartCost.setM_strNewE2CostInYen(m_strNewE2CostInYen);
			
			//calculate tba
			String monthlyEndCost = m_strMonthlyEndCost;
			BigDecimal b_tba = null;
			endCost = endCost != null ? endCost : new BigDecimal(0);
			b_tba = endCost.subtract(!Utility.isStringNullOrEmpty(monthlyEndCost) ? new BigDecimal(monthlyEndCost) : new BigDecimal(0.0000));
			m_strE2Tba = b_tba!=null ? df.format(b_tba) : "0.0000";
					
			//calculate tba in Yen
			String monthlyEndCostInYen = m_strMonthlyEndCostInYen;
			BigDecimal b_tbaInYen = null;
			endCostInYen = endCostInYen != null ? endCostInYen : new BigDecimal(0);
			b_tbaInYen = endCostInYen.subtract(!Utility.isStringNullOrEmpty(monthlyEndCostInYen) ? new BigDecimal(monthlyEndCostInYen) : new BigDecimal(0.0000));
			m_strE2TbaInYen = b_tbaInYen!=null ? df.format(b_tbaInYen) : "0.0000"; 
		}
		catch (Exception e) {
			handleSystemException(e, null);
		}
		logger.debug("\n Exiting onE2AdjAmtChange() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on change of 'MPC Monthly End Cost' 
	 */
	public void onMPCCostChange(){
		
		logger.debug("\n Entering onMPCCostChange() method ");
		
		try{
			DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);
			BigDecimal endCost = new BigDecimal(selectedReviewPartCost.getM_strNewE2Cost());
			BigDecimal endCostInYen = new BigDecimal(selectedReviewPartCost.getM_strNewE2CostInYen());
			
			//calculate tba
			String monthlyEndCost = m_strMonthlyEndCost;
			BigDecimal b_tba = null;
			endCost = endCost != null ? endCost : new BigDecimal(0);
			b_tba = endCost.subtract(!Utility.isStringNullOrEmpty(monthlyEndCost) ? new BigDecimal(monthlyEndCost) : new BigDecimal(0.0000));
			m_strE2Tba = b_tba!=null ? df.format(b_tba) : "0.0000";
					

			m_strMonthlyEndCostInYen = defaultCost;
			if(fobRate.compareTo(new BigDecimal(0))!=0){
				m_strMonthlyEndCostInYen = df.format((!Utility.isStringNullOrEmpty(monthlyEndCost) && exRate!=null && fobRate!=null) ?  new BigDecimal(monthlyEndCost).multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0).toString();
			}
			
			//calculate tba in Yen
			BigDecimal b_tbaInYen = null;
			endCostInYen = endCostInYen != null ? endCostInYen : new BigDecimal(0);
			b_tbaInYen = endCostInYen.subtract(!Utility.isStringNullOrEmpty(m_strMonthlyEndCostInYen) ? new BigDecimal(m_strMonthlyEndCostInYen) : new BigDecimal(0.0000));
			m_strE2TbaInYen = b_tbaInYen!=null ? df.format(b_tbaInYen) : "0.0000"; 
		}
		catch (Exception e) {
			handleSystemException(e, null);
		}
		logger.debug("\n Exiting onMPCCostChange() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on change of 'Quote System Process Cost' 
	 */
	public void onPqpcChange(String partQuoteProcessYen){
		
		logger.debug("\n Entering onPqpcChange() method ");
		
		try{
			DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);
			
			//Uncomment Above line and remove below if else block when USD-JPY changes are reverted back
			BigDecimal endCost;
			if(selectedReviewPartCost.getM_nSupplierNumber().contains("JN")){
				endCost = new BigDecimal(df.format((!Utility.isStringNullOrEmpty(m_strProcEndCostInYen) && exRate!=null && fobRate!=null) ?  new BigDecimal(m_strProcEndCostInYen).multiply(fobRate).divide(exRate, 4, RoundingMode.DOWN) : 0).toString());
			}else{
				endCost = !Utility.isStringNullOrEmpty(selectedReviewPartCost.getM_strNewProcessCost()) ? new BigDecimal(selectedReviewPartCost.getM_strNewProcessCost()) : new BigDecimal(0);
			}
			
			BigDecimal endCostInYen = !Utility.isStringNullOrEmpty(m_strProcEndCostInYen) ? new BigDecimal(m_strProcEndCostInYen) : new BigDecimal(0);
			
			//calculate tba
			String pqpc = m_strPartQuoteProcess;
			BigDecimal b_tba = null;
			endCost = endCost != null ? endCost : new BigDecimal(0);
			b_tba = endCost.subtract(!Utility.isStringNullOrEmpty(pqpc) ? new BigDecimal(pqpc) : new BigDecimal(0.0000));
			m_strProcessTba = b_tba!=null ? df.format(b_tba) : "0.0000";
					

			
			m_strPartQuoteProcessInYen = !Utility.isStringNullOrEmpty(partQuoteProcessYen)?partQuoteProcessYen:defaultCost;
			if(fobRate.compareTo(new BigDecimal(0))!=0 && Utility.isStringNullOrEmpty(partQuoteProcessYen)){
				m_strPartQuoteProcessInYen = df.format((!Utility.isStringNullOrEmpty(pqpc) && exRate!=null && fobRate!=null) ?  new BigDecimal(pqpc).multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0).toString();
			}
			
			//calculate tba in Yen
			BigDecimal b_tbaInYen = null;
			endCostInYen = endCostInYen != null ? endCostInYen : new BigDecimal(0);
			b_tbaInYen = endCostInYen.subtract(!Utility.isStringNullOrEmpty(m_strPartQuoteProcessInYen) ? new BigDecimal(m_strPartQuoteProcessInYen) : new BigDecimal(0.0000));
			m_strProcTbaInYen = b_tbaInYen!=null ? df.format(b_tbaInYen) : "0.0000"; 
		}
		catch (Exception e) {
			handleSystemException(e, null);
		}
		logger.debug("\n Exiting onPqpcChange() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on change of 'Quote System Process Cost' for Japan Supplier 
	 */
	public void onPqpcChangeJn(){
		
		logger.debug("\n Entering onPqpcChangeJn() method ");
		
		try{
			DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);

					
			m_strPartQuoteProcess = defaultCost;
			//Remove below line when USD-JPY changes are reverted back
			m_strPartQuoteProcessInYen= !Utility.isStringNullOrEmpty(m_strPartQuoteProcessInYen)?df.format(Double.parseDouble(m_strPartQuoteProcessInYen)):defaultCost;
			if(fobRate.compareTo(new BigDecimal(0))!=0){
				m_strPartQuoteProcess = df.format((!Utility.isStringNullOrEmpty(m_strPartQuoteProcessInYen) && exRate!=null && fobRate!=null) ?  new BigDecimal(m_strPartQuoteProcessInYen).multiply(fobRate).divide(exRate, 4, RoundingMode.DOWN) : 0).toString();
			}
			onPqpcChange(m_strPartQuoteProcessInYen);
			
		}
		catch (Exception e) {
			handleSystemException(e, null);
		}
		logger.debug("\n Exiting onPqpcChangeJn() method ");
	}
	
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on change of 'Purchase Adjustment Amount'
	 * Code is retained as can be used when Purchase changes are editable
	 * Not tested code - may require changes
	 */
	public void onPurAdjAmtChange(){
		logger.debug("\n Entering onPurAdjAmtChange() method ");
		String baseCost = selectedReviewPartCost.getM_strPurchaseBaseCost();
		String baseCostInYen = selectedReviewPartCost.getM_strPurchaseBaseCostInYen();
		BigDecimal adjustedBaseCost = null;
		
		//calculate purchase adjusted base cost
		if(!Utility.isStringNullOrEmpty(baseCost)){
			adjustedBaseCost = new BigDecimal(baseCost).add(!Utility.isStringNullOrEmpty(m_strPurAdjmtAmt) ? new BigDecimal(m_strPurAdjmtAmt) : new BigDecimal(0.0000));
		} 			
		m_strPurAdjustedAmt = adjustedBaseCost!=null ? adjustedBaseCost.toString() : "0.0000";
		
		//TODO convert adjustment amount in Yen
		//m_strPurAdjmtAmtInYen = 
		
		//calculate purchase adjusted base cost in Yen
		BigDecimal adjustedBaseCostInYen = null;
		if(!Utility.isStringNullOrEmpty(baseCostInYen)){
			adjustedBaseCostInYen = new BigDecimal(baseCostInYen).add(!Utility.isStringNullOrEmpty(m_strPurAdjmtAmtInYen) ? new BigDecimal(m_strPurAdjmtAmtInYen) : new BigDecimal(0.0000));
		} 			
		m_strPurAdjustedAmtInYen = adjustedBaseCostInYen!=null ? adjustedBaseCostInYen.toString() : "0.0000";
		
		//calculate purchase end cost
		String currMnthCostChng = selectedReviewPartCost.getM_strCurrMnthPurCostChng();
		BigDecimal endCost = null;
		if(adjustedBaseCost != null){
			endCost = adjustedBaseCost.add(!Utility.isStringNullOrEmpty(currMnthCostChng) ? new BigDecimal(currMnthCostChng) : new BigDecimal(0.0000));
		}
		m_strPurchaseEndCost = endCost!=null ? endCost.toString() : "0.0000";
		selectedReviewPartCost.setM_strNewPurchaseBaseCost(m_strPurchaseEndCost);
		
		//calculate purchase end cost in Yen
		String currMnthCostChngInYen= selectedReviewPartCost.getM_strCurrMnthPurCstChngInYen();
		BigDecimal endCostInYen = null;
		if(adjustedBaseCostInYen != null){
			endCostInYen = adjustedBaseCostInYen.add(!Utility.isStringNullOrEmpty(currMnthCostChngInYen) ? new BigDecimal(currMnthCostChngInYen) : new BigDecimal(0.0000));
		}
		m_strPurEndCostInYen = endCostInYen!=null ? endCostInYen.toString() : "0.0000";
		
		//calculate purchase tba
		String partQuotePurCost = selectedReviewPartCost.getM_strPartQuotePurchase();
		BigDecimal b_tba = null;
		if(endCost != null){
			b_tba = endCost.subtract(!Utility.isStringNullOrEmpty(partQuotePurCost) ? new BigDecimal(partQuotePurCost) : new BigDecimal(0.0000));
		}
		m_strPurchaseTba = b_tba!=null ? b_tba.toString() : "0.0000";
				
		//calculate purchase tba in Yen
		String partQuotePurCostInYen = selectedReviewPartCost.getM_strPartQuotePurchaseInYen();
		BigDecimal b_tbaInYen = null;
		if(endCost != null){
			b_tbaInYen = endCost.subtract(!Utility.isStringNullOrEmpty(partQuotePurCostInYen) ? new BigDecimal(partQuotePurCostInYen) : new BigDecimal(0.0000));
		}
		m_strPurTbaInYen = b_tbaInYen!=null ? b_tbaInYen.toString() : "0.0000";
		logger.debug("\n Exiting onPurAdjAmtChange() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on changing the 'Process Base Cost'
	 */
	//New argument, 'baseCostYen', is added so that if there is change in Japan Cost for Japan supplier, Process Cost for USD can be updated.
	public void onProcBaseCostChange(String baseCostYen){
		
		logger.debug("\n Entering onProcBaseCostChange() method ");
		
		try{
			DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);

			
			//calculate process adjusted base cost
			String baseCost = m_strBaseCost;
			String baseCostInYen =Utility.isStringNullOrEmpty(baseCostYen)?defaultCost:baseCostYen;
			BigDecimal adjustedBaseCost = null;
			if(!Utility.isStringNullOrEmpty(baseCost)){
				adjustedBaseCost = new BigDecimal(baseCost).add(!Utility.isStringNullOrEmpty(m_strAdjAmtReview) ? new BigDecimal(m_strAdjAmtReview) : new BigDecimal(0.0000));
				
				if(fobRate.compareTo(new BigDecimal(0))!=0 && Utility.isStringNullOrEmpty(baseCostYen))
					baseCostInYen = df.format(exRate!=null && fobRate!=null && !Utility.isStringNullOrEmpty(baseCost) ?  new BigDecimal(baseCost).multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0);
			}
			selectedReviewPartCost.setM_strProcessBaseCostInYen(baseCostInYen);
			m_strBaseCostInYen = baseCostInYen;
			m_strProcAdjustedAmt = adjustedBaseCost!=null ? df.format(adjustedBaseCost) : "";
			
			//calculate process adjusted base cost in yen
			BigDecimal adjustedBaseCostInYen = null;
			if(!Utility.isStringNullOrEmpty(baseCostInYen)){
				adjustedBaseCostInYen = new BigDecimal(baseCostInYen).add(!Utility.isStringNullOrEmpty(m_strProcAdjmtAmtInYen) ? new BigDecimal(m_strProcAdjmtAmtInYen) : new BigDecimal(0.0000));
			}
			m_strProcAdjustedAmtInYen = adjustedBaseCostInYen!=null ? adjustedBaseCostInYen.toString() : "0.0000";
			
			//calculate process end cost
			String currMnthCostChng = selectedReviewPartCost.getM_strCurrMnthCstChng();
			BigDecimal endCost = null;
			if(adjustedBaseCost != null){
				
				//Uncomment Above line and remove below line when USD-JPY changes are reverted back
				if(m_strSupplierNoReview.contains("JN"))
					endCost = adjustedBaseCost.add(!Utility.isStringNullOrEmpty(currMnthCostChng) ? new BigDecimal(currMnthCostChng).multiply(fobRate).divide(exRate, 4, RoundingMode.DOWN) : new BigDecimal(0.0000));
				else
					endCost = adjustedBaseCost.add(!Utility.isStringNullOrEmpty(currMnthCostChng) ? new BigDecimal(currMnthCostChng) : new BigDecimal(0.0000));
			}
			m_strProcessEndCost = endCost!=null ? df.format(endCost) : "0.0000";
			selectedReviewPartCost.setM_strNewProcessCost(m_strProcessEndCost);
			m_strNewProcessCost = m_strProcessEndCost;
			
			//calculate process end cost in yen
			String currMnthCostChngInYen = selectedReviewPartCost.getM_strCurrMnthCstChngInYen(); 
			BigDecimal endCostInYen = null;
			if(adjustedBaseCostInYen != null){
				endCostInYen = adjustedBaseCostInYen.add(!Utility.isStringNullOrEmpty(currMnthCostChngInYen) ? new BigDecimal(currMnthCostChngInYen) : new BigDecimal(0.0000));
			}
			m_strProcEndCostInYen = endCostInYen!=null ? df.format(endCostInYen) : "0.0000";
			
			//calculate process tba
			String partQuoteProcCost = m_strPartQuoteProcess;
			BigDecimal b_tba = null;
			if(endCost != null){
				b_tba = endCost.subtract(!Utility.isStringNullOrEmpty(partQuoteProcCost) ? new BigDecimal(partQuoteProcCost) : new BigDecimal(0.0000));
			}
			m_strProcessTba = b_tba!=null ? df.format(b_tba) : "0.0000";
					
			//calculate process tba in Yen
			String partQuoteProcCostInYen = m_strPartQuoteProcessInYen;
			BigDecimal b_tbaInYen = null;
			if(endCostInYen != null){
				b_tbaInYen = endCostInYen.subtract(!Utility.isStringNullOrEmpty(partQuoteProcCostInYen) ? new BigDecimal(partQuoteProcCostInYen) : new BigDecimal(0.0000));
			}
			m_strProcTbaInYen = b_tbaInYen!=null ? df.format(b_tbaInYen) : "0.0000"; 
		}
		catch (Exception e) {
			handleSystemException(e, null);
		}
		logger.debug("\n Exiting onProcBaseCostChange() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on changing the 'Process Base Cost Japan'
	 */
	public void onProcBaseCostChangeJn(){
		logger.debug("\n Entering onProcBaseCostChangeJn() method ");
		
		try{
			DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);
			
			//calculate process adjusted base cost
			String baseCost = defaultCost;
			
			//Uncomment Above line and remove below 2 lines when USD-JPY changes are reverted back
			String baseCostInYen = !Utility.isStringNullOrEmpty(m_strBaseCostInYen)?df.format(Double.parseDouble(m_strBaseCostInYen)):defaultCost;
			m_strBaseCostInYen=baseCostInYen;
			if(!Utility.isStringNullOrEmpty(baseCostInYen)){
				
				if(exRate.compareTo(new BigDecimal(0))!=0)
					baseCost = df.format(exRate!=null && fobRate!=null && !Utility.isStringNullOrEmpty(baseCostInYen) ?  new BigDecimal(baseCostInYen).multiply(fobRate).divide(exRate, 4, RoundingMode.DOWN) : 0);
			}
			m_strBaseCost=baseCost;
			onProcBaseCostChange(baseCostInYen);
		}
		catch (Exception e) {
			handleSystemException(e, null);
		}
		logger.debug("\n Exiting onProcBaseCostChangeJn() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on changing the 'NM CSS E2 Cost'
	 */
	public void onE2CostChange(){
		
		logger.debug("\n Entering onE2CostChange() method ");
		
		try{
			DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);
			
			//calculate adjusted nm css e2 cost
			String e2Cost = m_strBaseCost;
			String e2CostInYen = defaultCost;
			BigDecimal adjustedE2Cost = null;
			e2Cost = !Utility.isStringNullOrEmpty(e2Cost) ? e2Cost : "0";
				
			adjustedE2Cost = new BigDecimal(e2Cost).add(!Utility.isStringNullOrEmpty(m_strE2AdjmtAmt) ? new BigDecimal(m_strE2AdjmtAmt) : new BigDecimal(0.0000));
			m_strE2AdjustedAmt = adjustedE2Cost!=null ? adjustedE2Cost.toString() : "";
				

				
			if(fobRate.compareTo(new BigDecimal(0))!=0)
				e2CostInYen = df.format(exRate!=null && fobRate!=null ?  new BigDecimal(e2Cost).multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0);
			m_strBaseCostInYen = e2CostInYen;
			
			//calculate process adjusted E2 cost in yen
			BigDecimal adjustedE2CostInYen = null;
			if(!Utility.isStringNullOrEmpty(e2CostInYen)){
				adjustedE2CostInYen = new BigDecimal(e2CostInYen).add(!Utility.isStringNullOrEmpty(m_strE2AdjmtAmtInYen) ? new BigDecimal(m_strE2AdjmtAmtInYen) : new BigDecimal(0.0000));
			}
			m_strE2AdjustedAmtInYen = adjustedE2CostInYen!=null ? adjustedE2CostInYen.toString() : "0.0000";
			
			//calculate new adjusted nm css e2 cost
			BigDecimal currMnthCostChng = new BigDecimal(0.0000);
			BigDecimal currMnthCostChngInYen = new BigDecimal(0.0000);
			if(m_lReviewEventCostChgList!=null & !m_lReviewEventCostChgList.isEmpty()){
				for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
					
						currMnthCostChng = currMnthCostChng.add(costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
						currMnthCostChngInYen = currMnthCostChngInYen.add(costChangesDVO.getM_bigCostChangeAmtInYen() != null ? costChangesDVO.getM_bigCostChangeAmtInYen() : new BigDecimal(0.0000));
				}
			}
			
			BigDecimal newAdjustedCost = null;
			adjustedE2Cost = adjustedE2Cost != null ? adjustedE2Cost : new BigDecimal(0);
			newAdjustedCost = adjustedE2Cost.add(currMnthCostChng);
			selectedReviewPartCost.setM_strNewE2Cost(newAdjustedCost!=null ? newAdjustedCost.toString() : "0.0000");
			
			//calculate new adjusted nm css e2 cost
			BigDecimal newAdjustedCostInYen = null;
			adjustedE2CostInYen = adjustedE2CostInYen != null ? adjustedE2CostInYen : new BigDecimal(0);
			newAdjustedCostInYen = adjustedE2CostInYen.add(currMnthCostChngInYen);
			m_strNewE2CostInYen = newAdjustedCostInYen!=null ? newAdjustedCostInYen.toString() : "0.0000";
			selectedReviewPartCost.setM_strNewE2CostInYen(m_strNewE2CostInYen);
			
			//calculate tba
			String monthlyEndCost = m_strMonthlyEndCost;
			BigDecimal b_tba = null;
			newAdjustedCost = newAdjustedCost != null ? newAdjustedCost : new BigDecimal(0);
			b_tba = newAdjustedCost.subtract(!Utility.isStringNullOrEmpty(monthlyEndCost) ? new BigDecimal(monthlyEndCost) : new BigDecimal(0.0000));
			m_strE2Tba = b_tba!=null ? df.format(b_tba) : "0.0000";
					
			//calculate tba in Yen
			String monthlyEndCostInYen = m_strMonthlyEndCostInYen;
			BigDecimal b_tbaInYen = null;
			newAdjustedCostInYen = newAdjustedCostInYen != null ? newAdjustedCostInYen : new BigDecimal(0);
			b_tbaInYen = newAdjustedCostInYen.subtract(!Utility.isStringNullOrEmpty(monthlyEndCostInYen) ? new BigDecimal(monthlyEndCostInYen) : new BigDecimal(0.0000));
			m_strE2TbaInYen = b_tbaInYen!=null ? b_tbaInYen.toString() : "0.0000"; 
		}
		catch (Exception e) {
			handleSystemException(e, null);
		}
		logger.debug("\n Exiting onE2CostChange() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on click of 'Process Cost Change Amount' for MPC Event
	 * or Cost Change Amount for E2A Event 
	 */
	public void onProcessCostChngAmtClick(){
		logger.debug("\n Entering onProcessCostChngAmtClick() method ");
		DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);
		
		try{
			
			m_strQuoteComment = "";
			Date effDate = null;
			RequestDVO requestDVO = instantiateRequestDVO();
			EventPartCostDVO partCostDVO = new EventPartCostDVO();
			partCostDVO.setM_strPartNo(selectedReviewPartCost.getM_strPartNo());
			partCostDVO.setM_nSupplierNumber(selectedReviewPartCost.getM_nSupplierNumber());
			partCostDVO.setM_strPlantLoc(selectedReviewPartCost.getM_strPlantLoc());
			effDate = selectedReviewEventCostChanges.getM_strActQuoteDate()!=null ? Utility.convertStringToUtilDate(selectedReviewEventCostChanges.getM_strActQuoteDate(), "MM/dd/yyyy") : null;
			
			partCostDVO.setM_dateBegEffDate(effDate);
			requestDVO.setM_abstractDVO(partCostDVO);		
			m_strQuoteNo = eventProcessingService.getQuoteNumber(requestDVO); //get the quote number
			
			if(!"".equalsIgnoreCase(selectedReviewEventCostChanges.getM_strNewCostChngEntry())){
				costChngAmtJpy = "";
				BigDecimal cost = selectedReviewEventCostChanges.getM_bigCostChangeAmt();
				if(fobRate.compareTo(new BigDecimal(0))!=0)
					costChngAmtJpy = df.format(exRate!=null && fobRate!=null && cost!=null? cost.multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0);
			}
			else
				costChngAmtJpy = String.valueOf(selectedReviewEventCostChanges.getM_bigCostChangeAmtInYen());
			
			if(!Utility.isStringNullOrEmpty(m_strQuoteNo))
				m_strQuoteComment = eventProcessingService.getQuoteComment(m_strQuoteNo); //get the comments
			RequestContext.getCurrentInstance().update("maintainEventCostFormId:processAmtDetails");
			RequestContext.getCurrentInstance().execute("PF('processAmtDetails').show();");
		}
		catch (ApplicationException e) {
			handleApplicationException(e, null);
		}
		catch (Exception e) {
			handleSystemException(e, null);
		}
		
		logger.debug("\n Exiting onProcessCostChngAmtClick() method ");
	}
	
		
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on click of 'Purchase Cost Change Amount'
	 */
	public void onPurchaseCostChngAmtClick(ActionEvent event){
		logger.debug("\n Entering onPurchaseCostChngAmtClick() method ");
		DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);
		try{
			
			m_strQuoteComment = "";
			RequestDVO requestDVO = instantiateRequestDVO();
			EventPartCostDVO partCostDVO = new EventPartCostDVO();
			partCostDVO.setM_strPartNo(selectedReviewPartCost.getM_strPartNo());
			partCostDVO.setM_nSupplierNumber(selectedReviewPartCost.getM_nSupplierNumber());
			partCostDVO.setM_strPlantLoc(selectedReviewPartCost.getM_strPlantLoc());
			java.util.Date effDate = (java.util.Date) (selectedReviewEventPurCostChanges.getM_strActQuoteDate()!=null ? Utility.convertStringToUtilDate(selectedReviewEventPurCostChanges.getM_strActQuoteDate(), "MM/dd/yyyy") : null);
			
			partCostDVO.setM_dateBegEffDate(effDate);
			requestDVO.setM_abstractDVO(partCostDVO);		
			m_strQuoteNo = eventProcessingService.getQuoteNumber(requestDVO); //get the quote number
			
			if(!"".equalsIgnoreCase(selectedReviewEventCostChanges.getM_strNewCostChngEntry())){
				costChngAmtJpy = "";
				BigDecimal cost = selectedReviewEventCostChanges.getM_bigCostChangeAmt();
				if(fobRate.compareTo(new BigDecimal(0))!=0)
					costChngAmtJpy = df.format(exRate!=null && fobRate!=null && cost!=null? cost.multiply(exRate).divide(fobRate, 4, RoundingMode.DOWN) : 0);
			}
			else
				costChngAmtJpy = String.valueOf(selectedReviewEventPurCostChanges.getM_bigCostChangeAmtInYen());
			
			if(!Utility.isStringNullOrEmpty(m_strQuoteNo))
				m_strQuoteComment = eventProcessingService.getQuoteComment(m_strQuoteNo); //get the comments
			RequestContext.getCurrentInstance().update("maintainEventCostFormId:purchaseAmtDetails");
			RequestContext.getCurrentInstance().execute("PF('purchaseAmtDetails').show();");
		}
		catch (ApplicationException e) {
			handleApplicationException(e, null);
		}
		catch (Exception e) {
			handleSystemException(e, null);
		}
		logger.debug("\n Exiting onPurchaseCostChngAmtClick() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on change of 'Code'/'Reason'/'Effective Date' from Process Cost Changes grid 
	 * validates the process cost changes
	 */
	public void processProcessCostChanges(){
		logger.debug("\n Entering processProcessCostChanges() method ");
		String clientId = "maintainEventCostFormId:mpceCostValidationMsgs";
		if("E2CE".equalsIgnoreCase(selectedReviewPartCost.getM_strItemEventCode()))
			clientId = "maintainEventCostFormId:e2ceCostValidationMsgs";

			String effDate = selectedReviewEventCostChanges.getM_strNewQuoteDate();
			String code = selectedReviewEventCostChanges.getM_strCostChangeCode();
			
			String oldEffDate = selectedReviewEventCostChanges.getM_strActQuoteDate();
			String oldCode = selectedReviewEventCostChanges.getM_strOrigCostChangeCode();
			List<ReviewEventCostChangesDVO> dummyList = new ArrayList<ReviewEventCostChangesDVO>();
			
			if(selectedReviewEventCostChanges.getM_bigCostChangeAmt() != null && selectedReviewEventCostChanges.getM_bigCostChangeAmt().compareTo(new BigDecimal(0))==0 && 
					Utility.isStringNullOrEmpty(oldCode) && Utility.isStringNullOrEmpty(oldEffDate)){
				addMessage(FacesMessage.SEVERITY_WARN, "Deleted the row as cost amount was zero" , null, clientId);
				m_lReviewEventCostChgList.remove(selectedReviewEventCostChanges);
				
				//On removing the list contents resetting the row key
				int cnt = 0;
				for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
					costChangesDVO.setN_rowKeyIdRev(cnt++);
				}
				
				if(m_lReviewEventCostChgList!=null && m_lReviewEventCostChgList.size() > 0){
					selectedReviewEventCostChanges = m_lReviewEventCostChgList.get(0);
				}
				return;
			}
			
			dummyList = new ArrayList<ReviewEventCostChangesDVO>(m_lReviewEventCostChgList);
			if(dummyList!=null && dummyList.size() > 0){
				dummyList.remove(selectedReviewEventCostChanges);
				for(ReviewEventCostChangesDVO costChangesDVO : dummyList){
					if(!Utility.isStringNullOrEmpty(effDate)){
						if(effDate.equals(costChangesDVO.getM_strActQuoteDate()) && code.equalsIgnoreCase(costChangesDVO.getM_strOrigCostChangeCode())){
							
							if(!Utility.isStringNullOrEmpty(oldCode)){
								m_strCostChngConfirmMsg = "Process cost with Code '"+code +"' and Effective Date '"+effDate +" already exists. Record can not be modified";
								RequestContext.getCurrentInstance().update("maintainEventCostFormId:confirmDlgNoRecordModify");
								RequestContext.getCurrentInstance().execute("PF('confirmDlgNoRecordModify').show();");
								
								selectedReviewEventCostChanges.setM_strCostChangeCode(selectedReviewEventCostChanges.getM_strOrigCostChangeCode());
								selectedReviewEventCostChanges.setM_strNewQuoteDate(selectedReviewEventCostChanges.getM_strActQuoteDate());
								
								String selectedCodeReason = Utility.getMapKeyFromValue(m_hmpCostChangeCode, selectedReviewEventCostChanges.getM_strCostChangeCode());
								if(!Utility.isStringNullOrEmpty(selectedCodeReason)){
									selectedReviewEventCostChanges.setM_strCostChangeCode(selectedCodeReason.split("-")[0].trim());
									selectedReviewEventCostChanges.setM_strCodeDesc(selectedCodeReason.split("-")[1].trim());
								}
								return;
							}
							else{
								m_strCostChngConfirmMsg = "Process cost with Code '"+code +"' and Effective Date '"+effDate +" already exists. Do you want to modify amount?";
								RequestContext.getCurrentInstance().update("maintainEventCostFormId:costChangeConfirmDlg");
								RequestContext.getCurrentInstance().execute("PF('costChangeConfirmDlg').show();");
								return;
							}
						}
						else if(effDate.equals(costChangesDVO.getM_strNewQuoteDate()) && code.equalsIgnoreCase(costChangesDVO.getM_strCostChangeCode())){
							m_strCostChngConfirmMsg = "Process cost with Code '"+code +"' and Effective Date '"+effDate +" already exists. Do you want to modify amount?";
							RequestContext.getCurrentInstance().update("maintainEventCostFormId:costChangeConfirmDlg");
							RequestContext.getCurrentInstance().execute("PF('costChangeConfirmDlg').show();");
							return;
						}
					}
				}
			}
	
			selectedReviewEventCostChanges.setM_strNewCostChngEntry("Y");

		logger.debug("\n Exiting processProcessCostChanges() method ");
	}
	
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called by saveProcessCostChanges() method
	 * validates the process cost changes
	 */
	private boolean validateCostChanges(ReviewEventCostChangesDVO reviewEventCostChangesDVO){
		
		logger.debug("\n Entering validateProcessCostChange() method ");
		boolean isValid = true;

		
		if(reviewEventCostChangesDVO!=null){
			if(Utility.isStringNullOrEmpty(reviewEventCostChangesDVO.getM_strCostChangeCode())){
				isValid = false;
			}
			else if(Utility.isStringNullOrEmpty(reviewEventCostChangesDVO.getM_strCodeDesc())){
				isValid = false;
			}
			else if(reviewEventCostChangesDVO.getM_bigCostChangeAmt() == null){
				isValid = false;
			}
			else if(Utility.isStringNullOrEmpty(reviewEventCostChangesDVO.getM_strNewQuoteDate())){
				isValid = false;
			}
			else if(!onEffDateChange(reviewEventCostChangesDVO)){
				isValid = false;
			}
		}
		logger.debug("\n Exiting validateProcessCostChange() method ");
		return isValid;
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called by savePurchaseCostChanges() method
	 * validates the purchase cost changes
	 */
	public void processPurchaseCostChanges(){
		logger.debug("\n Entering savePurchaseCostChanges() method ");
		
		if(validateCostChanges(selectedReviewEventPurCostChanges)){
			String effDate = selectedReviewEventPurCostChanges.getM_strNewQuoteDate();
			String code = selectedReviewEventPurCostChanges.getM_strCostChangeCode();
			
			//Check if duplicate row(same code and effective date) is already added
			if(m_lReviewEventPurCostChgListNew != null){
				for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventPurCostChgListNew){
					if(effDate.equals(costChangesDVO.getM_strNewQuoteDate()) && code.equalsIgnoreCase(costChangesDVO.getM_strCostChangeCode())){
						addMessage(FacesMessage.SEVERITY_WARN, "Deleted the row as process cost with Code '"+code +"' and Effective Date '"+effDate +" already added." , null, null);
						m_lReviewEventPurCostChgList.remove(selectedReviewEventPurCostChanges);
						
						int size = m_lReviewEventPurCostChgList.size();
						if(size > 1){
							selectedReviewEventPurCostChanges = m_lReviewEventPurCostChgList.get(size-1);
						}
						else if(size == 1){
							selectedReviewEventPurCostChanges = m_lReviewEventPurCostChgList.get(0);
						}
						return;
					}
				}
			}
			
			if(m_lReviewEventPurCostChgListOrig!=null && m_lReviewEventPurCostChgListOrig.size() > 0){
				for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventPurCostChgListOrig){
					if(effDate.equals(costChangesDVO.getM_strNewQuoteDate()) && code.equalsIgnoreCase(costChangesDVO.getM_strCostChangeCode())){
						m_strCostChngConfirmMsg = "Purchase cost with Code '"+code +"' and Effective Date '"+effDate +" already exists. Do you want to modify amount?";
						RequestContext.getCurrentInstance().update("maintainEventCostFormId:purCostChangeConfirmDlg");
						RequestContext.getCurrentInstance().execute("PF('purCostChangeConfirmDlg').show();");
						return;
					}
				}
			}
			selectedReviewEventPurCostChanges.setM_strNewCostChngEntry("Y");
			selectedReviewEventPurCostChanges.setM_bIsAmtEditable(false);
			selectedReviewEventPurCostChanges.setM_bIsPurCodeEditable(false);
			selectedReviewEventPurCostChanges.setM_bIsPurReasonEditable(false);
			selectedReviewEventPurCostChanges.setM_bIsPurEffDateEditable(false);
			selectedReviewEventPurCostChanges.setM_bIsPurCommentsEditable(false);
				
			if(m_lReviewEventPurCostChgListNew == null){
				m_lReviewEventPurCostChgListNew = new ArrayList<ReviewEventCostChangesDVO>();
			}
			m_lReviewEventPurCostChgListNew.add(selectedReviewEventPurCostChanges);
		}
		logger.debug("\n Exiting savePurchaseCostChanges() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on confirmation to modify 'Process cost change amount'
	 */
	public void modifyProcessCostChngAmount(){
		
		if(m_lReviewEventCostChgList!=null && m_lReviewEventCostChgList.size() > 0){
			
			ReviewEventCostChangesDVO toBeRemoved = selectedReviewEventCostChanges;
			String effDate = selectedReviewEventCostChanges.getM_strNewQuoteDate();
			String code = selectedReviewEventCostChanges.getM_strCostChangeCode();
			
			if(m_lReviewEventCostChgList.contains(toBeRemoved)){
				m_lReviewEventCostChgList.remove(toBeRemoved);
			}
			
			ReviewEventCostChangesDVO toBeUpdated = null;
			for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
				if(effDate.equals(costChangesDVO.getM_strNewQuoteDate()) && code.equalsIgnoreCase(costChangesDVO.getM_strCostChangeCode())){
					toBeUpdated = costChangesDVO;
					break;
				}
			}
			
			toBeUpdated.setM_bIsAmtEditable(true);
			toBeUpdated.setM_bIsProcCodeEditable(true);
			toBeUpdated.setM_bIsProcReasonEditable(true);
			toBeUpdated.setM_bIsProcEffDateEditable(true);
			toBeUpdated.setM_bIsProcCommentsEditable(true);
			toBeUpdated.setM_strNewCostChngEntry("N");
			
			//On removing the list contents resetting the row key
			int cnt = 0;
			for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
				costChangesDVO.setN_rowKeyIdRev(cnt++);
			}
			
			
			selectedReviewEventCostChanges = toBeUpdated;
			resetDataGrid("maintainEventCostFormId:costChangesGrid");
		}
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on confirmation to modify purchase cost change amount
	 */
	public void modifyPurchaseCostChngAmount(){
		
		if(m_lReviewEventPurCostChgList!=null && m_lReviewEventPurCostChgList.size() > 0){
			
			ReviewEventCostChangesDVO toBeRemoved = selectedReviewEventPurCostChanges;
			String effDate = selectedReviewEventPurCostChanges.getM_strNewQuoteDate();
			String code = selectedReviewEventPurCostChanges.getM_strCostChangeCode();
			
			if(m_lReviewEventPurCostChgList.contains(selectedReviewEventPurCostChanges)){
				m_lReviewEventPurCostChgList.remove(selectedReviewEventPurCostChanges);
			}
			
			ReviewEventCostChangesDVO toBeUpdated = null;
			for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventPurCostChgList){
				if(effDate.equals(costChangesDVO.getM_strNewQuoteDate()) && code.equalsIgnoreCase(costChangesDVO.getM_strCostChangeCode())){
					toBeUpdated = costChangesDVO;
					break;
				}
			}
			
			toBeUpdated.setM_bIsAmtEditable(true);
			toBeUpdated.setM_bIsProcCodeEditable(false);
			toBeUpdated.setM_bIsProcReasonEditable(false);
			toBeUpdated.setM_bIsProcEffDateEditable(false);
			toBeUpdated.setM_bIsProcCommentsEditable(false);
			toBeUpdated.setM_strNewCostChngEntry("N");
			m_lReviewEventPurCostChgList.add(0, toBeUpdated);
			
			//On removing the list contents resetting the row key
			int cnt = 0;
			for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventPurCostChgList){
				costChangesDVO.setN_rowKeyIdRev(cnt++);
			}
			
			if(m_lReviewEventPurCostChgList!=null && m_lReviewEventPurCostChgList.size() > 0){
				selectedReviewEventPurCostChanges = m_lReviewEventPurCostChgList.get(0);
			}
			resetDataGrid("maintainEventCostFormId:costChangesGrid");
		}
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on confirmation to modify process cost change amount
	 */
	public void modifyE2ceCostChngAmount(){
		
		if(m_lReviewEventCostChgList!=null && m_lReviewEventCostChgList.size() > 0){
			
			ReviewEventCostChangesDVO toBeRemoved = selectedReviewEventCostChanges;
			String effDate = selectedReviewEventCostChanges.getM_strNewQuoteDate();
			String code = selectedReviewEventCostChanges.getM_strCostChangeCode();
			
			if(m_lReviewEventCostChgList.contains(toBeRemoved)){
				m_lReviewEventCostChgList.remove(toBeRemoved);
			}
			
			ReviewEventCostChangesDVO toBeUpdated = null;
			for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
				if(effDate.equals(costChangesDVO.getM_strNewQuoteDate()) && code.equalsIgnoreCase(costChangesDVO.getM_strCostChangeCode())){
					toBeUpdated = costChangesDVO;
					break;
				}
			}
			
			toBeUpdated.setM_bIsAmtEditable(true);
			toBeUpdated.setM_bIsProcCodeEditable(true);
			toBeUpdated.setM_bIsProcReasonEditable(true);
			toBeUpdated.setM_bIsProcEffDateEditable(true);
			toBeUpdated.setM_bIsProcCommentsEditable(true);
			toBeUpdated.setM_strNewCostChngEntry("N");
			
			//On removing the list contents resetting the row key
			int cnt = 0;
			for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
				costChangesDVO.setN_rowKeyIdRev(cnt++);
			}

			selectedReviewEventCostChanges = toBeUpdated;
			resetDataGrid("maintainEventCostFormId:costChangesGridE2ce");
		}
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on click of 'No' for modify process amount 
	 */
	public void donotModifyProcAmt() {
		if("code".equals(m_strOnChangeOf)){
			selectedReviewEventCostChanges.setM_strCostChangeCode("");
			selectedReviewEventCostChanges.setM_strCodeDesc("");
		}
		else if("date".equals(m_strOnChangeOf)){
			selectedReviewEventCostChanges.setM_strNewQuoteDate("");
		}
		RequestContext.getCurrentInstance().scrollTo("maintainEventCostFormId:costChangesGrid");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on click of 'No' for modify purchase amount 
	 */
	public void donotModifyPurAmt() {
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on click of 'No' for modify cost change amount for E2A  
	 */
	public void donotModifyCstChgAmt() {
		if("code".equals(m_strOnChangeOf)){
			selectedReviewEventCostChanges.setM_strCostChangeCode("");
			selectedReviewEventCostChanges.setM_strCodeDesc("");
		}
		else if("date".equals(m_strOnChangeOf)){
			selectedReviewEventCostChanges.setM_strNewQuoteDate("");
		}
		RequestContext.getCurrentInstance().scrollTo("maintainEventCostFormId:costChangesGridE2ce");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Added as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on click of 'No' for modify purchase amount 
	 */
	public String[] validateActEventIsAttachedToBudget(RequestDVO requestDVO){
		
		logger.debug("\n Entering validateActEventIsAttachedToBudget ");
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		String[] attachedBudgetEvent = new String[2];
		try{
			EventPartCostDVO partCostDVO = (EventPartCostDVO) requestDVO.getM_abstractDVO();
			attachedBudgetEvent = eventProcessingService.validateActEventIsAttachedToBudget(requestDVO);
		}
		catch (Exception e) {
			
		}
		
		logger.debug("\n Exiting validateActEventIsAttachedToBudget ");
		return attachedBudgetEvent;
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Added as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on changing the process change amount
	 */
	public void onProcessAmtChange(AjaxBehaviorEvent event){
		

		String clientId = event.getComponent().getClientId(getFacesContext());
		String rowId = clientId!=null ? clientId.split(":")[2] : "";
		
		String effDate = selectedReviewEventCostChanges.getM_strNewQuoteDate();
		String code = selectedReviewEventCostChanges.getM_strCostChangeCode();

		selectedReviewEventCostChanges.setM_boolIsEdited(true);
		
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Added as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on changing the purchase change amount
	 */
	public void onPurchaseAmtChange(){
		String effDate = selectedReviewEventPurCostChanges.getM_strNewQuoteDate();
		String code = selectedReviewEventPurCostChanges.getM_strCostChangeCode();

		if(m_lReviewEventPurCostChgList!=null && m_lReviewEventPurCostChgList.size() > 0){
			for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventPurCostChgList){
				if((!Utility.isStringNullOrEmpty(effDate) && !Utility.isStringNullOrEmpty(code)) && effDate.equals(costChangesDVO.getM_strNewQuoteDate()) && code.equalsIgnoreCase(costChangesDVO.getM_strCostChangeCode()) && 
						!"".equals(costChangesDVO.getM_strNewCostChngEntry())){
					costChangesDVO.setM_bigCostChangeAmt(selectedReviewEventPurCostChanges.getM_bigCostChangeAmt());	
					break;
				}
			}
		}
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Added as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on changing the purchase change amount
	 */
	public void clearPurCostChanges(){
		m_lReviewEventPurCostChgList = new ArrayList<ReviewEventCostChangesDVO>();
		RequestContext.getCurrentInstance().execute("PF('confirmOkDialogMPCE').hide();");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Added as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on confirmation to apply cost changes to budget event
	 * changes applied to both Act and attached Budget event
	 */
	public void applyCostChangesToActAndBudget(){
		try{
			List<ReviewEventCostChangesDVO> dummyList = new ArrayList<ReviewEventCostChangesDVO>();
			dummyList.addAll(m_lReviewEventCostChgList);
			reviewCostChangesOk();
			applyChangesToAttachedBudgetEvt(dummyList);
		}
		catch (ApplicationException e) {
			handleApplicationException(e, null);
		}
		catch (Exception e) {
			handleException(e);
		}
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Added as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on confirmation to apply cost changes to budget event 
	 */
	public void applyChangesToAttachedBudgetEvt(List<ReviewEventCostChangesDVO> dummyList){
		EventPartCostDVO partCostDVO = selectedReviewPartCost;
		selectedReviewPartCost.setM_strFromCurrency("USD");
		selectedReviewPartCost.setM_strToCurrency("JPY");
		RequestDVO requestDVO = instantiateRequestDVO();
		
		HashMap hashMap = new HashMap();
		HashMapDVO hashMapDVO = new HashMapDVO();
		
		//Loop to remove not validated cost changes

		hashMap.put(ApplicationConstantsIF.HMAP_KEY.REVIEW_COST_CHANGES_DT, dummyList);
		hashMap.put(ApplicationConstantsIF.HMAP_KEY.SELECTED_EVENT_PART_COST_DVO, partCostDVO);
		hashMapDVO.setM_hmpMap(hashMap);
		requestDVO.setM_abstractDVO(hashMapDVO);
		
		try{
			boolean isSuccess = eventProcessingService.applyCostChangesToAttachedBudgetEvt(requestDVO);
			
			if(!isSuccess)
				addMessage(FacesMessage.SEVERITY_ERROR, "Unable to update costs for Attached Budget Event", "", null);
		}
		catch (ApplicationException e) {
			handleApplicationException(e, null);
		}
		catch (Exception e) {
			handleException(e);
		}
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on change of 'Code'/'Reason'/'Effective Date' from Process Cost Changes grid for E2A Events
	 * validates the process cost changes
	 */
	public void processCostChangesE2ce(){
		logger.debug("\n Entering processCostChangesE2ce() method ");
		String clientId = "maintainEventCostFormId:mpceCostValidationMsgs";
		
		String effDate = selectedReviewEventCostChanges.getM_strNewQuoteDate();
		String code = selectedReviewEventCostChanges.getM_strCostChangeCode();
		
		String oldEffDate = selectedReviewEventCostChanges.getM_strActQuoteDate();
		String oldCode = selectedReviewEventCostChanges.getM_strOrigCostChangeCode();
		List<ReviewEventCostChangesDVO> dummyList = new ArrayList<ReviewEventCostChangesDVO>();
		
		if(selectedReviewEventCostChanges.getM_bigCostChangeAmt() != null && selectedReviewEventCostChanges.getM_bigCostChangeAmt().compareTo(new BigDecimal(0))==0 && 
				Utility.isStringNullOrEmpty(oldCode) && Utility.isStringNullOrEmpty(oldEffDate)){
			addMessage(FacesMessage.SEVERITY_WARN, "Deleted the row as cost amount was zero" , null, clientId);
			m_lReviewEventCostChgList.remove(selectedReviewEventCostChanges);
			
			//On removing the list contents resetting the row key
			int cnt = 0;
			for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
				costChangesDVO.setN_rowKeyIdRev(cnt++);
			}
			
			if(m_lReviewEventCostChgList!=null && m_lReviewEventCostChgList.size() > 0){
				selectedReviewEventCostChanges = m_lReviewEventCostChgList.get(0);
			}
			return;
		}
		
		dummyList = new ArrayList<ReviewEventCostChangesDVO>(m_lReviewEventCostChgList);
		if(dummyList!=null && dummyList.size() > 0){
			dummyList.remove(selectedReviewEventCostChanges);
			for(ReviewEventCostChangesDVO costChangesDVO : dummyList){
				if(!Utility.isStringNullOrEmpty(effDate)){
					if(effDate.equals(costChangesDVO.getM_strActQuoteDate()) && code.equalsIgnoreCase(costChangesDVO.getM_strOrigCostChangeCode())){
						
						if(!Utility.isStringNullOrEmpty(oldCode)){
							m_strCostChngConfirmMsg = "Process cost with Code '"+code +"' and Effective Date '"+effDate +" already exists. Record can not be modified";
							RequestContext.getCurrentInstance().update("maintainEventCostFormId:confirmDlgNoRecordModify");
							RequestContext.getCurrentInstance().execute("PF('confirmDlgNoRecordModify').show();");
							
							selectedReviewEventCostChanges.setM_strCostChangeCode(selectedReviewEventCostChanges.getM_strOrigCostChangeCode());
							selectedReviewEventCostChanges.setM_strNewQuoteDate(selectedReviewEventCostChanges.getM_strActQuoteDate());
							
							String selectedCodeReason = Utility.getMapKeyFromValue(m_hmpCostChangeCode, selectedReviewEventCostChanges.getM_strCostChangeCode());
							if(!Utility.isStringNullOrEmpty(selectedCodeReason)){
								selectedReviewEventCostChanges.setM_strCostChangeCode(selectedCodeReason.split("-")[0].trim());
								selectedReviewEventCostChanges.setM_strCodeDesc(selectedCodeReason.split("-")[1].trim());
							}
							return;
						}
						else{
							m_strCostChngConfirmMsg = "Process cost with Code '"+code +"' and Effective Date '"+effDate +" already exists. Do you want to modify amount?";
							RequestContext.getCurrentInstance().update("maintainEventCostFormId:costChangeConfirmDlgE2ce");
							RequestContext.getCurrentInstance().execute("PF('costChangeConfirmDlgE2ce').show();");
							return;
						}
					}
					else if(effDate.equals(costChangesDVO.getM_strNewQuoteDate()) && code.equalsIgnoreCase(costChangesDVO.getM_strCostChangeCode())){
						m_strCostChngConfirmMsg = "Process cost with Code '"+code +"' and Effective Date '"+effDate +" already exists. Do you want to modify amount?";
						RequestContext.getCurrentInstance().update("maintainEventCostFormId:costChangeConfirmDlgE2ce");
						RequestContext.getCurrentInstance().execute("PF('costChangeConfirmDlgE2ce').show();");
						return;
					}
				}
			}
		}

		selectedReviewEventCostChanges.setM_strNewCostChngEntry("Y");		
		logger.debug("\n Exiting processCostChangesE2ce() method ");
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Changes done as part of Use case: 22 - Perform Cost Maintenance
	 * This method is called on click of 'Validate Row' button for E2A Events
	 * validates the process cost changes
	 * @throws ApplicationException 
	 */
	private void getExchangeRates(EventPartCostDVO selectedReviewPartCost) throws ApplicationException{
		RequestDVO requestDVO = instantiateRequestDVO();
		selectedReviewPartCost.setM_strFromCurrency("USD");
		selectedReviewPartCost.setM_strToCurrency("JPY");
		if("BUCE".equals(selectedReviewPartCost.getM_strItemEventCode())){
			selectedReviewPartCost.setM_strAttachedBudgetEvt(selectedReviewPartCost.getM_strEventName());
			selectedReviewPartCost.setM_budgetEvtRev(selectedReviewPartCost.getM_bigEventRev());
		}
		requestDVO.setM_abstractDVO(selectedReviewPartCost);
		Object[] rates = eventProcessingService.getExchangeRatesJPY(requestDVO);
		exRate = (BigDecimal) rates[0];
		fobRate = (BigDecimal) rates[1];
	}

	class Item{
		private String label;
		private String value;
		private String toolTip;
		public String getLabel() {
			return label;
		}
		public void setLabel(String label) {
			this.label = label;
		}
		public String getValue() {
			return value;
		}
		public void setValue(String value) {
			this.value = value;
		}
		public String getToolTip() {
			return toolTip;
		}
		public void setToolTip(String toolTip) {
			this.toolTip = toolTip;
		}
	}

	/**
	 * @param eventProcessingService the eventProcessingService to set
	 */
	public void setEventProcessingService(
			EventProcessingService eventProcessingService) {
		this.eventProcessingService = eventProcessingService;
	}


	/**
	 * @return the m_strEventName
	 */
	public String getM_strEventName() {
		return m_strEventName;
	}

	/**
	 * @param eventName the m_strEventName to set
	 */
	public void setM_strEventName(String eventName) {
		m_strEventName = eventName;
	}

	/**
	 * @return the m_strEventDesc
	 */
	public String getM_strEventDesc() {
		return m_strEventDesc;
	}

	/**
	 * @param eventDesc the m_strEventDesc to set
	 */
	public void setM_strEventDesc(String eventDesc) {
		m_strEventDesc = eventDesc;
	}

	/**
	 * @return the m_strPartNo
	 */
	public String getM_strPartNo() {
		return m_strPartNo;
	}

	/**
	 * @param partNo the m_strPartNo to set
	 */
	public void setM_strPartNo(String partNo) {
		m_strPartNo = partNo;
	}

	/**
	 * @return the m_strProcGrp
	 */
	public String getM_strProcGrp() {
		return m_strProcGrp;
	}

	/**
	 * @param procGrp the m_strProcGrp to set
	 */
	public void setM_strProcGrp(String procGrp) {
		m_strProcGrp = procGrp;
	}

	/**
	 * @return the m_strPartColor
	 */
	public String getM_strPartColor() {
		return m_strPartColor;
	}

	/**
	 * @param partColor the m_strPartColor to set
	 */
	public void setM_strPartColor(String partColor) {
		m_strPartColor = partColor;
	}

	/**
	 * @return the m_strCostCategory
	 */
	public String getM_strCostCategory() {
		return m_strCostCategory;
	}

	/**
	 * @param costCategory the m_strCostCategory to set
	 */
	public void setM_strCostCategory(String costCategory) {
		m_strCostCategory = costCategory;
	}

	/**
	 * @return the m_strPlantCode
	 */
	public String getM_strPlantCode() {
		return m_strPlantCode;
	}

	/**
	 * @param plantCode the m_strPlantCode to set
	 */
	public void setM_strPlantCode(String plantCode) {
		m_strPlantCode = plantCode;
	}

	/**
	 * @return the m_strSupplierNumber
	 */
	public String getM_strSupplierNumber() {
		return m_strSupplierNumber;
	}

	/**
	 * @param supplierNumber the m_strSupplierNumber to set
	 */
	public void setM_strSupplierNumber(String supplierNumber) {
		m_strSupplierNumber = supplierNumber.toUpperCase();
	}

	/**
	 * @return the m_strSupplierName
	 */
	public String getM_strSupplierName() {
		return m_strSupplierName;
	}

	/**
	 * @param supplierName the m_strSupplierName to set
	 */
	public void setM_strSupplierName(String supplierName) {
		m_strSupplierName = supplierName;
	}

	/**
	 * @return the m_strRptingCurrCode
	 */
	public String getM_strRptingCurrCode() {
		return m_strRptingCurrCode;
	}

	/**
	 * @param rptingCurrCode the m_strRptingCurrCode to set
	 */
	public void setM_strRptingCurrCode(String rptingCurrCode) {
		m_strRptingCurrCode = rptingCurrCode;
	}

	/**
	 * @return the m_strPmtCurrCode
	 */
	public String getM_strPmtCurrCode() {
		return m_strPmtCurrCode;
	}

	/**
	 * @param pmtCurrCode the m_strPmtCurrCode to set
	 */
	public void setM_strPmtCurrCode(String pmtCurrCode) {
		m_strPmtCurrCode = pmtCurrCode;
	}

	/**
	 * @return the m_strDesignSec
	 */
	public String getM_strDesignSec() {
		return m_strDesignSec;
	}

	/**
	 * @param designSec the m_strDesignSec to set
	 */
	public void setM_strDesignSec(String designSec) {
		m_strDesignSec = designSec;
	}

	/**
	 * @return the m_strCarryExc
	 */
	public String getM_strCarryExc() {
		return m_strCarryExc;
	}

	/**
	 * @param carryExc the m_strCarryExc to set
	 */
	public void setM_strCarryExc(String carryExc) {
		m_strCarryExc = carryExc;
	}

	/**
	 * @return the m_boolNoApp
	 */
	public boolean isM_boolNoApp() {
		return m_boolNoApp;
	}

	/**
	 * @param noApp the m_boolNoApp to set
	 */
	public void setM_boolNoApp(boolean noApp) {
		m_boolNoApp = noApp;
	}

	/**
	 * @return the m_boolNoCost
	 */
	public boolean isM_boolNoCost() {
		return m_boolNoCost;
	}

	/**
	 * @param noCost the m_boolNoCost to set
	 */
	public void setM_boolNoCost(boolean noCost) {
		m_boolNoCost = noCost;
	}

	/**
	 * @return the m_boolNoInvest
	 */
	public boolean isM_boolNoInvest() {
		return m_boolNoInvest;
	}

	/**
	 * @param noInvest the m_boolNoInvest to set
	 */
	public void setM_boolNoInvest(boolean noInvest) {
		m_boolNoInvest = noInvest;
	}

	/**
	 * @return the m_strEventType
	 */
	public String getM_strEventType() {
		return m_strEventType;
	}

	/**
	 * @param eventType the m_strEventType to set
	 */
	public void setM_strEventType(String eventType) {
		m_strEventType = eventType;
	}

	/**
	 * @return the m_strProductType
	 */
	public String getM_strProductType() {
		return m_strProductType;
	}

	/**
	 * @param productType the m_strProductType to set
	 */
	public void setM_strProductType(String productType) {
		m_strProductType = productType;
	}

	/**
	 * @return the m_hmpEventName
	 */
	public LinkedHashMap getM_hmpEventName() {
		return m_hmpEventName;
	}

	/**
	 * @param eventName the m_hmpEventName to set
	 */
	public void setM_hmpEventName(LinkedHashMap eventName) {
		m_hmpEventName = eventName;
	}

	/**
	 * @return the m_hmpProcGrp
	 */
	public LinkedHashMap getM_hmpProcGrp() {
		return m_hmpProcGrp;
	}

	/**
	 * @param procGrp the m_hmpProcGrp to set
	 */
	public void setM_hmpProcGrp(LinkedHashMap procGrp) {
		m_hmpProcGrp = procGrp;
	}
	/**
	 * @return the m_hmpPartColor
	 */
	public LinkedHashMap getM_hmpPartColor() {
		return m_hmpPartColor;
	}

	/**
	 * @param partColor the m_hmpPartColor to set
	 */
	public void setM_hmpPartColor(LinkedHashMap partColor) {
		m_hmpPartColor = partColor;
	}

	/**
	 * @return the m_hmpDesignSection
	 */
	public LinkedHashMap getM_hmpDesignSection() {
		return m_hmpDesignSection;
	}

	/**
	 * @param designSection the m_hmpDesignSection to set
	 */
	public void setM_hmpDesignSection(LinkedHashMap designSection) {
		m_hmpDesignSection = designSection;
	}

	/**
	 * @return the m_hmpCarryExclusive
	 */
	public LinkedHashMap getM_hmpCarryExclusive() {
		return m_hmpCarryExclusive;
	}

	/**
	 * @param carryExclusive the m_hmpCarryExclusive to set
	 */
	public void setM_hmpCarryExclusive(LinkedHashMap carryExclusive) {
		m_hmpCarryExclusive = carryExclusive;
	}

	/**
	 * @return the m_hmpCostCategory
	 */
	public LinkedHashMap getM_hmpCostCategory() {
		return m_hmpCostCategory;
	}

	/**
	 * @param costCategory the m_hmpCostCategory to set
	 */
	public void setM_hmpCostCategory(LinkedHashMap costCategory) {
		m_hmpCostCategory = costCategory;
	}

	/**
	 * @return the hashMapDVO
	 */
	public HashMapDVO getHashMapDVO() {
		return hashMapDVO;
	}

	/**
	 * @param hashMapDVO the hashMapDVO to set
	 */
	public void setHashMapDVO(HashMapDVO hashMapDVO) {
		this.hashMapDVO = hashMapDVO;
	}

	/**
	 * @return the hMap
	 */
	public HashMap getHMap() {
		return hMap;
	}

	/**
	 * @param map the hMap to set
	 */
	public void setHMap(HashMap map) {
		hMap = map;
	}

	/**
	 * @return the m_eventPartList
	 */
	public ArrayList<EventPartDVO> getM_eventPartList() {
		return m_eventPartList;
	}

	/**
	 * @param partList the m_eventPartList to set
	 */
	public void setM_eventPartList(ArrayList<EventPartDVO> partList) {
		m_eventPartList = partList;
	}

	/**
	 * @return the m_hmpPaymentCurr
	 */
	public LinkedHashMap getM_hmpPaymentCurr() {
		return m_hmpPaymentCurr;
	}

	/**
	 * @param paymentCurr the m_hmpPaymentCurr to set
	 */
	public void setM_hmpPaymentCurr(LinkedHashMap paymentCurr) {
		m_hmpPaymentCurr = paymentCurr;
	}

	/**
	 * @return the m_leventPartCostList
	 */
	public List<EventPartCostDVO> getM_leventPartCostList() {
		return m_leventPartCostList;
	}

	/**
	 * @param partCostList the m_leventPartCostList to set
	 */
	public void setM_leventPartCostList(List<EventPartCostDVO> partCostList) {
		m_leventPartCostList = partCostList;
	}

	/**
	 * @return the m_lSelectedEventPartCostList
	 */
	public List<EventPartCostDVO> getM_lSelectedEventPartCostList() {
		return m_lSelectedEventPartCostList;
	}

	/**
	 * @param selectedEventPartCostList the m_lSelectedEventPartCostList to set
	 */
	public void setM_lSelectedEventPartCostList(
			List<EventPartCostDVO> selectedEventPartCostList) {
		m_lSelectedEventPartCostList = selectedEventPartCostList;
	}

	/**
	 * @return the m_Sp506
	 */
	public boolean isM_Sp506() {
		return m_Sp506;
	}

	/**
	 * @param sp506 the m_Sp506 to set
	 */
	public void setM_Sp506(boolean sp506) {
		m_Sp506 = sp506;
	}

	/**
	 * @return the m_Sp615
	 */
	public boolean isM_Sp615() {
		return m_Sp615;
	}

	/**
	 * @param sp615 the m_Sp615 to set
	 */
	public void setM_Sp615(boolean sp615) {
		m_Sp615 = sp615;
	}

	/**
	 * @return the m_hmpPlantCode
	 */
	public LinkedHashMap getM_hmpPlantCode() {
		return m_hmpPlantCode;
	}

	/**
	 * @param plantCode the m_hmpPlantCode to set
	 */
	public void setM_hmpPlantCode(LinkedHashMap plantCode) {
		m_hmpPlantCode = plantCode;
	}

	/**
	 * @return the m_selectedPart
	 */
	public EventPartDVO getM_selectedPart() {
		return m_selectedPart;
	}

	/**
	 * @param part the m_selectedPart to set
	 */
	public void setM_selectedPart(EventPartDVO part) {
		m_selectedPart = part;
	}

	/**
	 * @return the m_strEventParamName
	 */
	public String getM_strEventParamName() {
		return m_strEventParamName;
	}

	/**
	 * @param eventParamName the m_strEventParamName to set
	 */
	public void setM_strEventParamName(String eventParamName) {
		m_strEventParamName = eventParamName;
	}

	/**
	 * @return the m_hmpItemCostCode
	 */
	public LinkedHashMap getM_hmpItemCostCode() {
		return m_hmpItemCostCode;
	}

	/**
	 * @param itemCostCode the m_hmpItemCostCode to set
	 */
	public void setM_hmpItemCostCode(LinkedHashMap itemCostCode) {
		m_hmpItemCostCode = itemCostCode;
	}

	/**
	 * @return the m_hmpEventNme
	 */
	public LinkedHashMap getM_hmpEventNme() {
		return m_hmpEventNme;
	}

	/**
	 * @param eventNme the m_hmpEventNme to set
	 */
	public void setM_hmpEventNme(LinkedHashMap eventNme) {
		m_hmpEventNme = eventNme;
	}

	/**
	 * @return the m_hmpEvntNme
	 */
	public LinkedHashMap getM_hmpEvntNme() {
		return m_hmpEvntNme;
	}

	/**
	 * @param evntNme the m_hmpEvntNme to set
	 */
	public void setM_hmpEvntNme(LinkedHashMap evntNme) {
		m_hmpEvntNme = evntNme;
	}

	/**
	 * @return the m_strItemEventCode
	 */
	public String getM_strItemEventCode() {
		return m_strItemEventCode;
	}

	/**
	 * @param itemEventCode the m_strItemEventCode to set
	 */
	public void setM_strItemEventCode(String itemEventCode) {
		m_strItemEventCode = itemEventCode;
	}

	/**
	 * @return the m_intEventRevision
	 */
	public int getM_intEventRevision() {
		return m_intEventRevision;
	}

	/**
	 * @param eventRevision the m_intEventRevision to set
	 */
	public void setM_intEventRevision(int eventRevision) {
		m_intEventRevision = eventRevision;
	}

	/**
	 * @return the m_bigEventRevision
	 */
	public BigDecimal getM_bigEventRevision() {
		return m_bigEventRevision;
	}

	/**
	 * @param eventRevision the m_bigEventRevision to set
	 */
	public void setM_bigEventRevision(BigDecimal eventRevision) {
		m_bigEventRevision = eventRevision;
	}

	/**
	 * @return the selectedEventPartCost
	 */
	public EventPartCostDVO getSelectedEventPartCost() {
		return selectedEventPartCost;
	}

	/**
	 * @param selectedEventPartCost the selectedEventPartCost to set
	 */
	public void setSelectedEventPartCost(EventPartCostDVO selectedEventPartCost) {
		this.selectedEventPartCost = selectedEventPartCost;
	}

	/**
	 * @return the selectedReviewPartCost
	 */
	public EventPartCostDVO getSelectedReviewPartCost() {
		return selectedReviewPartCost;
	}

	/**
	 * @param selectedReviewPartCost the selectedReviewPartCost to set
	 */
	public void setSelectedReviewPartCost(EventPartCostDVO selectedReviewPartCost) {
		this.selectedReviewPartCost = selectedReviewPartCost;
	}

	public String getM_strPartNoReview() {
		return m_strPartNoReview;
	}

	public void setM_strPartNoReview(String partNoReview) {
		m_strPartNoReview = partNoReview;
	}

	public String getM_strPartColorReview() {
		return m_strPartColorReview;
	}

	public void setM_strPartColorReview(String partColorReview) {
		m_strPartColorReview = partColorReview;
	}

	public String getM_strSupplierNoReview() {
		return m_strSupplierNoReview;
	}

	public void setM_strSupplierNoReview(String supplierNoReview) {
		m_strSupplierNoReview = supplierNoReview;
	}

	public String getM_strPlantLocReview() {
		return m_strPlantLocReview;
	}

	public void setM_strPlantLocReview(String plantLocReview) {
		m_strPlantLocReview = plantLocReview;
	}

	/**
	 * @return the m_strPartNoReviewDlg
	 */
	public String getM_strPartNoReviewDlg() {
		return m_strPartNoReviewDlg;
	}

	/**
	 * @param partNoReviewDlg the m_strPartNoReviewDlg to set
	 */
	public void setM_strPartNoReviewDlg(String partNoReviewDlg) {
		m_strPartNoReviewDlg = partNoReviewDlg;
	}

	/**
	 * @return the m_strPartColorReviewDlg
	 */
	public String getM_strPartColorReviewDlg() {
		return m_strPartColorReviewDlg;
	}

	/**
	 * @param partColorReviewDlg the m_strPartColorReviewDlg to set
	 */
	public void setM_strPartColorReviewDlg(String partColorReviewDlg) {
		m_strPartColorReviewDlg = partColorReviewDlg;
	}

	/**
	 * @return the m_strSupplierNoReviewDlg
	 */
	public String getM_strSupplierNoReviewDlg() {
		return m_strSupplierNoReviewDlg;
	}

	/**
	 * @param supplierNoReviewDlg the m_strSupplierNoReviewDlg to set
	 */
	public void setM_strSupplierNoReviewDlg(String supplierNoReviewDlg) {
		m_strSupplierNoReviewDlg = supplierNoReviewDlg;
	}

	/**
	 * @return the m_strPlantLocReviewDlg
	 */
	public String getM_strPlantLocReviewDlg() {
		return m_strPlantLocReviewDlg;
	}

	/**
	 * @param plantLocReviewDlg the m_strPlantLocReviewDlg to set
	 */
	public void setM_strPlantLocReviewDlg(String plantLocReviewDlg) {
		m_strPlantLocReviewDlg = plantLocReviewDlg;
	}

	/**
	 * @return the m_dBeDrwCostReviewDlg
	 */
	public Double getM_dBeDrwCostReviewDlg() {
		return m_dBeDrwCostReviewDlg;
	}

	/**
	 * @param beDrwCostReviewDlg the m_dBeDrwCostReviewDlg to set
	 */
	public void setM_dBeDrwCostReviewDlg(Double beDrwCostReviewDlg) {
		m_dBeDrwCostReviewDlg = beDrwCostReviewDlg;
	}

	/**
	 * @return the m_dAdjBeDrwCostReviewDlg
	 */
	public Double getM_dAdjBeDrwCostReviewDlg() {
		return m_dAdjBeDrwCostReviewDlg;
	}

	/**
	 * @param adjBeDrwCostReviewDlg the m_dAdjBeDrwCostReviewDlg to set
	 */
	public void setM_dAdjBeDrwCostReviewDlg(Double adjBeDrwCostReviewDlg) {
		m_dAdjBeDrwCostReviewDlg = adjBeDrwCostReviewDlg;
	}

	/**
	 * @return the m_lReviewEventCostChgList
	 */
	public List<ReviewEventCostChangesDVO> getM_lReviewEventCostChgList() {
		return m_lReviewEventCostChgList;
	}

	/**
	 * @param reviewEventCostChgList the m_lReviewEventCostChgList to set
	 */
	public void setM_lReviewEventCostChgList(
			List<ReviewEventCostChangesDVO> reviewEventCostChgList) {
		m_lReviewEventCostChgList = reviewEventCostChgList;
	}

	/**
	 * @return the m_strCostChangeCode
	 */
	public String getM_strCostChangeCode() {
		return m_strCostChangeCode;
	}

	/**
	 * @param costChangeCode the m_strCostChangeCode to set
	 */
	public void setM_strCostChangeCode(String costChangeCode) {
		m_strCostChangeCode = costChangeCode;
	}

	/**
	 * @return the m_strCodeDesc
	 */
	public String getM_strCodeDesc() {
		return m_strCodeDesc;
	}

	/**
	 * @param codeDesc the m_strCodeDesc to set
	 */
	public void setM_strCodeDesc(String codeDesc) {
		m_strCodeDesc = codeDesc;
	}

	/**
	 * @return the m_bigCostChgAmt
	 */
	public BigDecimal getM_bigCostChgAmt() {
		return m_bigCostChgAmt;
	}

	/**
	 * @param costChgAmt the m_bigCostChgAmt to set
	 */
	public void setM_bigCostChgAmt(BigDecimal costChgAmt) {
		m_bigCostChgAmt = costChgAmt;
	}

	/**
	 * @return the m_dtNewQtEffDt
	 */
	public Date getM_dtNewQtEffDt() {
		return m_dtNewQtEffDt;
	}

	/**
	 * @param newQtEffDt the m_dtNewQtEffDt to set
	 */
	public void setM_dtNewQtEffDt(Date newQtEffDt) {
		m_dtNewQtEffDt = newQtEffDt;
	}

	/**
	 * @return the m_strComment
	 */
	public String getM_strComment() {
		return m_strComment;
	}

	/**
	 * @param comment the m_strComment to set
	 */
	public void setM_strComment(String comment) {
		m_strComment = comment;
	}

	/**
	 * @return the m_hmpEventNamePrdVol
	 */
	public LinkedHashMap getM_hmpEventNamePrdVol() {
		return m_hmpEventNamePrdVol;
	}

	/**
	 * @param eventNamePrdVol the m_hmpEventNamePrdVol to set
	 */
	public void setM_hmpEventNamePrdVol(LinkedHashMap eventNamePrdVol) {
		m_hmpEventNamePrdVol = eventNamePrdVol;
	}

	/**
	 * @return the m_hmpEvntNmePrdVolMap
	 */
	public LinkedHashMap getM_hmpEvntNmePrdVolMap() {
		return m_hmpEvntNmePrdVolMap;
	}

	/**
	 * @param evntNmePrdVolMap the m_hmpEvntNmePrdVolMap to set
	 */
	public void setM_hmpEvntNmePrdVolMap(LinkedHashMap evntNmePrdVolMap) {
		m_hmpEvntNmePrdVolMap = evntNmePrdVolMap;
	}

	/**
	 * @return the m_hmpItemCostCodePrdVol
	 */
	public LinkedHashMap getM_hmpItemCostCodePrdVol() {
		return m_hmpItemCostCodePrdVol;
	}

	/**
	 * @param itemCostCodePrdVol the m_hmpItemCostCodePrdVol to set
	 */
	public void setM_hmpItemCostCodePrdVol(LinkedHashMap itemCostCodePrdVol) {
		m_hmpItemCostCodePrdVol = itemCostCodePrdVol;
	}

	/**
	 * @return the m_strEventNamePrdVol
	 */
	public String getM_strEventNamePrdVol() {
		return m_strEventNamePrdVol;
	}

	/**
	 * @param eventNamePrdVol the m_strEventNamePrdVol to set
	 */
	public void setM_strEventNamePrdVol(String eventNamePrdVol) {
		m_strEventNamePrdVol = eventNamePrdVol;
	}

	/**
	 * @return the m_bigEventRevPrdVol
	 */
	public BigDecimal getM_bigEventRevPrdVol() {
		return m_bigEventRevPrdVol;
	}

	/**
	 * @param eventRevPrdVol the m_bigEventRevPrdVol to set
	 */
	public void setM_bigEventRevPrdVol(BigDecimal eventRevPrdVol) {
		m_bigEventRevPrdVol = eventRevPrdVol;
	}

	/**
	 * @return the m_hmpPlantLocPrdVolMap
	 */
	public LinkedHashMap getM_hmpPlantLocPrdVolMap() {
		return m_hmpPlantLocPrdVolMap;
	}

	/**
	 * @param plantLocPrdVolMap the m_hmpPlantLocPrdVolMap to set
	 */
	public void setM_hmpPlantLocPrdVolMap(LinkedHashMap plantLocPrdVolMap) {
		m_hmpPlantLocPrdVolMap = plantLocPrdVolMap;
	}

	/**
	 * @return the m_hmpPlantLocPrdVol
	 */
	public LinkedHashMap getM_hmpPlantLocPrdVol() {
		return m_hmpPlantLocPrdVol;
	}

	/**
	 * @param plantLocPrdVol the m_hmpPlantLocPrdVol to set
	 */
	public void setM_hmpPlantLocPrdVol(LinkedHashMap plantLocPrdVol) {
		m_hmpPlantLocPrdVol = plantLocPrdVol;
	}

	/**
	 * @return the m_strPlantLocPrdVol
	 */
	public String getM_strPlantLocPrdVol() {
		return m_strPlantLocPrdVol;
	}

	/**
	 * @param plantLocPrdVol the m_strPlantLocPrdVol to set
	 */
	public void setM_strPlantLocPrdVol(String plantLocPrdVol) {
		m_strPlantLocPrdVol = plantLocPrdVol;
	}

	/**
	 * @return the m_strEventNameValue
	 */
	public String getM_strEventNameValue() {
		return m_strEventNameValue;
	}

	/**
	 * @param eventNameValue the m_strEventNameValue to set
	 */
	public void setM_strEventNameValue(String eventNameValue) {
		m_strEventNameValue = eventNameValue;
	}

	/**
	 * @return the m_strModelPrdVol
	 */
	public String getM_strModelPrdVol() {
		return m_strModelPrdVol;
	}

	/**
	 * @param modelPrdVol the m_strModelPrdVol to set
	 */
	public void setM_strModelPrdVol(String modelPrdVol) {
		m_strModelPrdVol = modelPrdVol;
	}

	/**
	 * @return the m_hmpModelPrdVolMap
	 */
	public LinkedHashMap getM_hmpModelPrdVolMap() {
		return m_hmpModelPrdVolMap;
	}

	/**
	 * @param modelPrdVolMap the m_hmpModelPrdVolMap to set
	 */
	public void setM_hmpModelPrdVolMap(LinkedHashMap modelPrdVolMap) {
		m_hmpModelPrdVolMap = modelPrdVolMap;
	}

	/**
	 * @return the m_hmpTypePrdVolMap
	 */
	public LinkedHashMap getM_hmpTypePrdVolMap() {
		return m_hmpTypePrdVolMap;
	}

	/**
	 * @param typePrdVolMap the m_hmpTypePrdVolMap to set
	 */
	public void setM_hmpTypePrdVolMap(LinkedHashMap typePrdVolMap) {
		m_hmpTypePrdVolMap = typePrdVolMap;
	}

	/**
	 * @return the m_strTypePrdVol
	 */
	public String getM_strTypePrdVol() {
		return m_strTypePrdVol;
	}

	/**
	 * @param typePrdVol the m_strTypePrdVol to set
	 */
	public void setM_strTypePrdVol(String typePrdVol) {
		m_strTypePrdVol = typePrdVol;
	}

	/**
	 * @return the m_hmpOptionPrdVolMap
	 */
	public LinkedHashMap getM_hmpOptionPrdVolMap() {
		return m_hmpOptionPrdVolMap;
	}

	/**
	 * @param optionPrdVolMap the m_hmpOptionPrdVolMap to set
	 */
	public void setM_hmpOptionPrdVolMap(LinkedHashMap optionPrdVolMap) {
		m_hmpOptionPrdVolMap = optionPrdVolMap;
	}

	/**
	 * @return the m_strOptionPrdVol
	 */
	public String getM_strOptionPrdVol() {
		return m_strOptionPrdVol;
	}

	/**
	 * @param optionPrdVol the m_strOptionPrdVol to set
	 */
	public void setM_strOptionPrdVol(String optionPrdVol) {
		m_strOptionPrdVol = optionPrdVol;
	}

	/**
	 * @return the m_strPrdVolRadio
	 */
	public String getM_strPrdVolRadio() {
		return m_strPrdVolRadio;
	}

	/**
	 * @param prdVolRadio the m_strPrdVolRadio to set
	 */
	public void setM_strPrdVolRadio(String prdVolRadio) {
		m_strPrdVolRadio = prdVolRadio;
	}


	/**
	 * @return the m_leventPrdVolList
	 */
	public List<EventProdVolDVO> getM_leventPrdVolList() {
		return m_leventPrdVolList;
	}

	/**
	 * @param prdVolList the m_leventPrdVolList to set
	 */
	public void setM_leventPrdVolList(List<EventProdVolDVO> prdVolList) {
		m_leventPrdVolList = prdVolList;
	}

	/**
	 * @return the m_nPrdVolMnthRadio
	 */
	public Integer getM_nPrdVolMnthRadio() {
		return m_nPrdVolMnthRadio;
	}

	/**
	 * @param prdVolMnthRadio the m_nPrdVolMnthRadio to set
	 */
	public void setM_nPrdVolMnthRadio(Integer prdVolMnthRadio) {
		m_nPrdVolMnthRadio = prdVolMnthRadio;
	}

	/**
	 * @return the m_Mnth12
	 */
	public boolean isM_Mnth12() {
		return m_Mnth12;
	}

	/**
	 * @param mnth12 the m_Mnth12 to set
	 */
	public void setM_Mnth12(boolean mnth12) {
		m_Mnth12 = mnth12;
	}

	/**
	 * @return the m_Mnth15
	 */
	public boolean isM_Mnth15() {
		return m_Mnth15;
	}

	/**
	 * @param mnth15 the m_Mnth15 to set
	 */
	public void setM_Mnth15(boolean mnth15) {
		m_Mnth15 = mnth15;
	}

	/**
	 * @return the selectedEventPrdVol
	 */
	public EventProdVolDVO getSelectedEventPrdVol() {
		return selectedEventPrdVol;
	}

	/**
	 * @param selectedEventPrdVol the selectedEventPrdVol to set
	 */
	public void setSelectedEventPrdVol(EventProdVolDVO selectedEventPrdVol) {
		this.selectedEventPrdVol = selectedEventPrdVol;
	}

	/**
	 * @return the rowKeyPrdVol
	 */
	public int getRowKeyPrdVol() {
		return rowKeyPrdVol;
	}

	/**
	 * @param rowKeyPrdVol the rowKeyPrdVol to set
	 */
	public void setRowKeyPrdVol(int rowKeyPrdVol) {
		this.rowKeyPrdVol = rowKeyPrdVol;
	}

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

	/**
	 * @return the m_strType
	 */
	public String getM_strType() {
		return m_strType;
	}

	/**
	 * @param type the m_strType to set
	 */
	public void setM_strType(String type) {
		m_strType = type;
	}

	/**
	 * @return the m_strOption
	 */
	public String getM_strOption() {
		return m_strOption;
	}

	/**
	 * @param option the m_strOption to set
	 */
	public void setM_strOption(String option) {
		m_strOption = option;
	}

	/**
	 * @return the m_strCatCode
	 */
	public String getM_strCatCode() {
		return m_strCatCode;
	}

	/**
	 * @param catCode the m_strCatCode to set
	 */
	public void setM_strCatCode(String catCode) {
		m_strCatCode = catCode;
	}

	/**
	 * @return the m_bigTotal
	 */
	public BigDecimal getM_bigTotal() {
		return m_bigTotal;
	}

	/**
	 * @param total the m_bigTotal to set
	 */
	public void setM_bigTotal(BigDecimal total) {
		m_bigTotal = total;
	}

	/**
	 * @return the m_bigJan
	 */
	public BigDecimal getM_bigJan() {
		return m_bigJan;
	}

	/**
	 * @param jan the m_bigJan to set
	 */
	public void setM_bigJan(BigDecimal jan) {
		m_bigJan = jan;
	}

	/**
	 * @return the m_bigFeb
	 */
	public BigDecimal getM_bigFeb() {
		return m_bigFeb;
	}

	/**
	 * @param feb the m_bigFeb to set
	 */
	public void setM_bigFeb(BigDecimal feb) {
		m_bigFeb = feb;
	}

	/**
	 * @return the m_bigMar
	 */
	public BigDecimal getM_bigMar() {
		return m_bigMar;
	}

	/**
	 * @param mar the m_bigMar to set
	 */
	public void setM_bigMar(BigDecimal mar) {
		m_bigMar = mar;
	}

	/**
	 * @return the m_bigApr
	 */
	public BigDecimal getM_bigApr() {
		return m_bigApr;
	}

	/**
	 * @param apr the m_bigApr to set
	 */
	public void setM_bigApr(BigDecimal apr) {
		m_bigApr = apr;
	}

	/**
	 * @return the m_bigMay
	 */
	public BigDecimal getM_bigMay() {
		return m_bigMay;
	}

	/**
	 * @param may the m_bigMay to set
	 */
	public void setM_bigMay(BigDecimal may) {
		m_bigMay = may;
	}

	/**
	 * @return the m_bigJun
	 */
	public BigDecimal getM_bigJun() {
		return m_bigJun;
	}

	/**
	 * @param jun the m_bigJun to set
	 */
	public void setM_bigJun(BigDecimal jun) {
		m_bigJun = jun;
	}

	/**
	 * @return the m_bigJul
	 */
	public BigDecimal getM_bigJul() {
		return m_bigJul;
	}

	/**
	 * @param jul the m_bigJul to set
	 */
	public void setM_bigJul(BigDecimal jul) {
		m_bigJul = jul;
	}

	/**
	 * @return the m_bigAug
	 */
	public BigDecimal getM_bigAug() {
		return m_bigAug;
	}

	/**
	 * @param aug the m_bigAug to set
	 */
	public void setM_bigAug(BigDecimal aug) {
		m_bigAug = aug;
	}

	/**
	 * @return the m_bigSep
	 */
	public BigDecimal getM_bigSep() {
		return m_bigSep;
	}

	/**
	 * @param sep the m_bigSep to set
	 */
	public void setM_bigSep(BigDecimal sep) {
		m_bigSep = sep;
	}

	/**
	 * @return the m_bigOct
	 */
	public BigDecimal getM_bigOct() {
		return m_bigOct;
	}

	/**
	 * @param oct the m_bigOct to set
	 */
	public void setM_bigOct(BigDecimal oct) {
		m_bigOct = oct;
	}

	/**
	 * @return the m_bigNov
	 */
	public BigDecimal getM_bigNov() {
		return m_bigNov;
	}

	/**
	 * @param nov the m_bigNov to set
	 */
	public void setM_bigNov(BigDecimal nov) {
		m_bigNov = nov;
	}

	/**
	 * @return the m_bigDec
	 */
	public BigDecimal getM_bigDec() {
		return m_bigDec;
	}

	/**
	 * @param dec the m_bigDec to set
	 */
	public void setM_bigDec(BigDecimal dec) {
		m_bigDec = dec;
	}

	/**
	 * @return the m_bigNjan
	 */
	public BigDecimal getM_bigNjan() {
		return m_bigNjan;
	}

	/**
	 * @param njan the m_bigNjan to set
	 */
	public void setM_bigNjan(BigDecimal njan) {
		m_bigNjan = njan;
	}

	/**
	 * @return the m_bigNfeb
	 */
	public BigDecimal getM_bigNfeb() {
		return m_bigNfeb;
	}

	/**
	 * @param nfeb the m_bigNfeb to set
	 */
	public void setM_bigNfeb(BigDecimal nfeb) {
		m_bigNfeb = nfeb;
	}

	/**
	 * @return the m_bigNmar
	 */
	public BigDecimal getM_bigNmar() {
		return m_bigNmar;
	}

	/**
	 * @param nmar the m_bigNmar to set
	 */
	public void setM_bigNmar(BigDecimal nmar) {
		m_bigNmar = nmar;
	}

	/**
	 * @return the m_strBeDrwCostReview
	 */
	public String getM_strBeDrwCostReview() {
		return m_strBeDrwCostReview;
	}

	/**
	 * @param beDrwCostReview the m_strBeDrwCostReview to set
	 */
	public void setM_strBeDrwCostReview(String beDrwCostReview) {
		m_strBeDrwCostReview = beDrwCostReview;
	}

	/**
	 * @return the m_strAdjBeDrwCostReview
	 */
	public String getM_strAdjBeDrwCostReview() {
		return m_strAdjBeDrwCostReview;
	}

	/**
	 * @param adjBeDrwCostReview the m_strAdjBeDrwCostReview to set
	 */
	public void setM_strAdjBeDrwCostReview(String adjBeDrwCostReview) {
		m_strAdjBeDrwCostReview = adjBeDrwCostReview;
	}

	/**
	 * @return the m_bGBBaseCost
	 */
	public boolean isM_bGBBaseCost() {
		return m_bGBBaseCost;
	}

	/**
	 * @param baseCost the m_bGBBaseCost to set
	 */
	public void setM_bGBBaseCost(boolean baseCost) {
		m_bGBBaseCost = baseCost;
	}

	/**
	 * @return the m_bGBEntireEvt
	 */
	public boolean isM_bGBEntireEvt() {
		return m_bGBEntireEvt;
	}

	/**
	 * @param entireEvt the m_bGBEntireEvt to set
	 */
	public void setM_bGBEntireEvt(boolean entireEvt) {
		m_bGBEntireEvt = entireEvt;
	}

	/**
	 * @return the m_bBCDataCheckOk
	 */
	public boolean isM_bBCDataCheckOk() {
		return m_bBCDataCheckOk;
	}

	/**
	 * @param dataCheckOk the m_bBCDataCheckOk to set
	 */
	public void setM_bBCDataCheckOk(boolean dataCheckOk) {
		m_bBCDataCheckOk = dataCheckOk;
	}

	/**
	 * @return the m_bApplyEnabled
	 */
	public boolean isM_bApplyEnabled() {
		return m_bApplyEnabled;
	}

	/**
	 * @param applyEnabled the m_bApplyEnabled to set
	 */
	public void setM_bApplyEnabled(boolean applyEnabled) {
		m_bApplyEnabled = applyEnabled;
	}

	/**
	 * @return the m_bDetailsEnabled
	 */
	public boolean isM_bDetailsEnabled() {
		return m_bDetailsEnabled;
	}

	/**
	 * @param detailsEnabled the m_bDetailsEnabled to set
	 */
	public void setM_bDetailsEnabled(boolean detailsEnabled) {
		m_bDetailsEnabled = detailsEnabled;
	}

	/**
	 * @return the m_bApplyVisibleFlag
	 */
	public boolean isM_bApplyVisibleFlag() {
		return m_bApplyVisibleFlag;
	}

	/**
	 * @param applyVisibleFlag the m_bApplyVisibleFlag to set
	 */
	public void setM_bApplyVisibleFlag(boolean applyVisibleFlag) {
		m_bApplyVisibleFlag = applyVisibleFlag;
	}

	/**
	 * @return the lookupBean
	 */
	public LookupBean getLookupBean() {
		return lookupBean;
	}

	/**
	 * @param lookupBean the lookupBean to set
	 */
	public void setLookupBean(LookupBean lookupBean) {
		this.lookupBean = lookupBean;
	}

	/**
	 * @return the m_bEditableDatatable
	 */
	public boolean isM_bEditableDatatable() {
		return m_bEditableDatatable;
	}

	/**
	 * @param editableDatatable the m_bEditableDatatable to set
	 */
	public void setM_bEditableDatatable(boolean editableDatatable) {
		m_bEditableDatatable = editableDatatable;
	}

	/**
	 * @return the m_strOkConfirmationMsg
	 */
	public String getM_strOkConfirmationMsg() {
		return m_strOkConfirmationMsg;
	}

	/**
	 * @param okConfirmationMsg the m_strOkConfirmationMsg to set
	 */
	public void setM_strOkConfirmationMsg(String okConfirmationMsg) {
		m_strOkConfirmationMsg = okConfirmationMsg;
	}

	public String getM_strOkErrorMsg() {
		return m_strOkErrorMsg;
	}

	public void setM_strOkErrorMsg(String okErrorMsg) {
		m_strOkErrorMsg = okErrorMsg;
	}

	/**
	 * @return the action
	 */
	public String getAction() {
		return action;
	}

	/**
	 * @param action the action to set
	 */
	public void setAction(String action) {
		this.action = action;
	}

	/**
	 * @return the m_strAdjAmtReview
	 */
	public String getM_strAdjAmtReview() {
		return m_strAdjAmtReview;
	}

	/**
	 * @param adjAmtReview the m_strAdjAmtReview to set
	 */
	public void setM_strAdjAmtReview(String adjAmtReview) {
		m_strAdjAmtReview = adjAmtReview;
	}

	/**
	 * @return the m_strAdjAmtCommentReview
	 */
	public String getM_strAdjAmtCommentReview() {
		return m_strAdjAmtCommentReview;
	}

	/**
	 * @param adjAmtCommentReview the m_strAdjAmtCommentReview to set
	 */
	public void setM_strAdjAmtCommentReview(String adjAmtCommentReview) {
		m_strAdjAmtCommentReview = adjAmtCommentReview;
	}


	/**
	 * @return the m_bEnabledOkApplyBtn
	 */
	public boolean isM_bEnabledOkApplyBtn() {
		return m_bEnabledOkApplyBtn;
	}

	/**
	 * @param enabledOkApplyBtn the m_bEnabledOkApplyBtn to set
	 */
	public void setM_bEnabledOkApplyBtn(boolean enabledOkApplyBtn) {
		m_bEnabledOkApplyBtn = enabledOkApplyBtn;
	}

	/**
	 * @return the m_bAdjBeDrwCostReview
	 */
	public BigDecimal getM_bAdjBeDrwCostReview() {
		return m_bAdjBeDrwCostReview;
	}

	/**
	 * @param adjBeDrwCostReview the m_bAdjBeDrwCostReview to set
	 */
	public void setM_bAdjBeDrwCostReview(BigDecimal adjBeDrwCostReview) {
		m_bAdjBeDrwCostReview = adjBeDrwCostReview;
	}

	/**
	 * @return the selectedReviewEventCostChanges
	 */
	public ReviewEventCostChangesDVO getSelectedReviewEventCostChanges() {
		return selectedReviewEventCostChanges;
	}

	/**
	 * @param selectedReviewEventCostChanges the selectedReviewEventCostChanges to set
	 */
	public void setSelectedReviewEventCostChanges(
			ReviewEventCostChangesDVO selectedReviewEventCostChanges) {
		this.selectedReviewEventCostChanges = selectedReviewEventCostChanges;
	}

	/**
	 * @return the m_strParentPage
	 */
	public String getM_strParentPage() {
		return m_strParentPage;
	}

	/**
	 * @param parentPage the m_strParentPage to set
	 */
	public void setM_strParentPage(String parentPage) {
		m_strParentPage = parentPage;
	}

	/**
	 * @return the m_strPmtCurrCodeForSearch
	 */
	public String getM_strPmtCurrCodeForSearch() {
		return m_strPmtCurrCodeForSearch;
	}

	/**
	 * @param pmtCurrCodeForSearch the m_strPmtCurrCodeForSearch to set
	 */
	public void setM_strPmtCurrCodeForSearch(String pmtCurrCodeForSearch) {
		m_strPmtCurrCodeForSearch = pmtCurrCodeForSearch;
	}

	/**
	 * @return the m_strEventLoadDt
	 */
	public String getM_strEventLoadDt() {
		return m_strEventLoadDt;
	}

	/**
	 * @param eventLoadDt the m_strEventLoadDt to set
	 */
	public void setM_strEventLoadDt(String eventLoadDt) {
		m_strEventLoadDt = eventLoadDt;
	}

	/**
	 * @return the m_bEventProdApplyBtn
	 */
	public boolean isM_bEventProdApplyBtn() {
		return m_bEventProdApplyBtn;
	}

	/**
	 * @param eventProdApplyBtn the m_bEventProdApplyBtn to set
	 */
	public void setM_bEventProdApplyBtn(boolean eventProdApplyBtn) {
		m_bEventProdApplyBtn = eventProdApplyBtn;
	}

	/**
	 * @return the m_dtNewQuoteDate
	 */
	public java.util.Date getM_dtNewQuoteDate() {
		return m_dtNewQuoteDate;
	}

	/**
	 * @param newQuoteDate the m_dtNewQuoteDate to set
	 */
	public void setM_dtNewQuoteDate(java.util.Date newQuoteDate) {
		m_dtNewQuoteDate = newQuoteDate;
	}

	/**
	 * @return the m_strNewQuoteDt
	 */
	public String getM_strNewQuoteDt() {
		return m_strNewQuoteDt;
	}

	/**
	 * @param newQuoteDt the m_strNewQuoteDt to set
	 */
	public void setM_strNewQuoteDt(String newQuoteDt) {
		m_strNewQuoteDt = newQuoteDt;
	}

	/**
	 * @return the costChangeUpdateValue
	 */
	public BigDecimal getCostChangeUpdateValue() {
		return costChangeUpdateValue;
	}

	/**
	 * @param costChangeUpdateValue the costChangeUpdateValue to set
	 */
	public void setCostChangeUpdateValue(BigDecimal costChangeUpdateValue) {
		this.costChangeUpdateValue = costChangeUpdateValue;
	}

	/**
	 * @return the m_hmpSelectedEventPartCostDetails
	 */
	public Map<String, EventPartCostDVO> getM_hmpSelectedEventPartCostDetails() {
		return m_hmpSelectedEventPartCostDetails;
	}

	/**
	 * @param selectedEventPartCostDetails the m_hmpSelectedEventPartCostDetails to set
	 */
	public void setM_hmpSelectedEventPartCostDetails(
			Map<String, EventPartCostDVO> selectedEventPartCostDetails) {
		m_hmpSelectedEventPartCostDetails = selectedEventPartCostDetails;
	}

	/**
	 * @return the m_strPartName
	 */
	public String getM_strPartName() {
		return m_strPartName;
	}

	/**
	 * @param partName the m_strPartName to set
	 */
	public void setM_strPartName(String partName) {
		m_strPartName = partName;
	}

	/**
	 * @return the m_bGBDrawingCost
	 */
	public boolean isM_bGBDrawingCost() {
		return m_bGBDrawingCost;
	}

	/**
	 * @param drawingCost the m_bGBDrawingCost to set
	 */
	public void setM_bGBDrawingCost(boolean drawingCost) {
		m_bGBDrawingCost = drawingCost;
	}

	/**
	 * @return the m_bEditableFields
	 */
	public boolean isM_bEditableFields() {
		return m_bEditableFields;
	}

	/**
	 * @param editableFields the m_bEditableFields to set
	 */
	public void setM_bEditableFields(boolean editableFields) {
		m_bEditableFields = editableFields;
	}

	/**
	 * @return the m_strDummyEventName
	 */
	public String getM_strDummyEventName() {
		return m_strDummyEventName;
	}

	/**
	 * @param dummyEventName the m_strDummyEventName to set
	 */
	public void setM_strDummyEventName(String dummyEventName) {
		m_strDummyEventName = dummyEventName;
	}

	/**
	 * @return the m_strDummyEventNamePrdVol
	 */
	public String getM_strDummyEventNamePrdVol() {
		return m_strDummyEventNamePrdVol;
	}

	/**
	 * @param dummyEventNamePrdVol the m_strDummyEventNamePrdVol to set
	 */
	public void setM_strDummyEventNamePrdVol(String dummyEventNamePrdVol) {
		m_strDummyEventNamePrdVol = dummyEventNamePrdVol;
	}

	/**
	 * @return the m_hmpPaymentCurrR
	 */
	public LinkedHashMap getM_hmpPaymentCurrR() {
		return m_hmpPaymentCurrR;
	}

	/**
	 * @param paymentCurrR the m_hmpPaymentCurrR to set
	 */
	public void setM_hmpPaymentCurrR(LinkedHashMap paymentCurrR) {
		m_hmpPaymentCurrR = paymentCurrR;
	}
	
	public boolean isFromCcdScrn() {
		return fromCcdScrn;
	}

	public void setFromCcdScrn(boolean fromCcdScrn) {
		this.fromCcdScrn = fromCcdScrn;
	}

	public String getM_strPartLevel() {
		return m_strPartLevel;
	}

	public void setM_strPartLevel(String partLevel) {
		m_strPartLevel = partLevel;
	}

	public boolean isM_bSupply() {
		return m_bSupply;
	}

	public void setM_bSupply(boolean supply) {
		m_bSupply = supply;
	}

	public LinkedHashMap getM_hmpCostChangeCode() {
		return m_hmpCostChangeCode;
	}

	public void setM_hmpCostChangeCode(LinkedHashMap costChangeCode) {
		m_hmpCostChangeCode = costChangeCode;
	}

	public LinkedHashMap getM_hmpCostChangeCodeReason() {
		return m_hmpCostChangeCodeReason;
	}

	public void setM_hmpCostChangeCodeReason(LinkedHashMap costChangeCodeReason) {
		m_hmpCostChangeCodeReason = costChangeCodeReason;
	}

	public List<ReviewEventCostChangesDVO> getM_lReviewEventPurCostChgList() {
		return m_lReviewEventPurCostChgList;
	}

	public void setM_lReviewEventPurCostChgList(
			List<ReviewEventCostChangesDVO> reviewEventPurCostChgList) {
		m_lReviewEventPurCostChgList = reviewEventPurCostChgList;
	}

	public ReviewEventCostChangesDVO getSelectedReviewEventPurCostChanges() {
		return selectedReviewEventPurCostChanges;
	}

	public void setSelectedReviewEventPurCostChanges(
			ReviewEventCostChangesDVO selectedReviewEventPurCostChanges) {
		this.selectedReviewEventPurCostChanges = selectedReviewEventPurCostChanges;
	}

	public boolean isM_bIsJapanPart() {
		return m_bIsJapanPart;
	}

	public void setM_bIsJapanPart(boolean isJapanPart) {
		m_bIsJapanPart = isJapanPart;
	}

	public String getM_strProcAdjustedAmt() {
		return m_strProcAdjustedAmt;
	}

	public void setM_strProcAdjustedAmt(String procAdjustedAmt) {
		m_strProcAdjustedAmt = procAdjustedAmt;
	}

	public String getM_strPurAdjustedAmt() {
		return m_strPurAdjustedAmt;
	}

	public void setM_strPurAdjustedAmt(String purAdjustedAmt) {
		m_strPurAdjustedAmt = purAdjustedAmt;
	}

	public String getM_strProcBaseCostInYen() {
		return m_strProcBaseCostInYen;
	}

	public void setM_strProcBaseCostInYen(String procBaseCostInYen) {
		m_strProcBaseCostInYen = procBaseCostInYen;
	}

	public String getM_strPurBaseCostInYen() {
		return m_strPurBaseCostInYen;
	}

	public void setM_strPurBaseCostInYen(String purBaseCostInYen) {
		m_strPurBaseCostInYen = purBaseCostInYen;
	}

	public String getM_strProcEndCostInYen() {
		return m_strProcEndCostInYen;
	}

	public void setM_strProcEndCostInYen(String procEndCostInYen) {
		m_strProcEndCostInYen = procEndCostInYen;
	}

	public String getM_strPurEndCostInYen() {
		return m_strPurEndCostInYen;
	}

	public void setM_strPurEndCostInYen(String purEndCostInYen) {
		m_strPurEndCostInYen = purEndCostInYen;
	}

	public String getM_strProcAdjmtAmtInYen() {
		return m_strProcAdjmtAmtInYen;
	}

	public void setM_strProcAdjmtAmtInYen(String procAdjmtAmtInYen) {
		m_strProcAdjmtAmtInYen = procAdjmtAmtInYen;
	}

	public String getM_strPurAdjmtAmtInYen() {
		return m_strPurAdjmtAmtInYen;
	}

	public void setM_strPurAdjmtAmtInYen(String purAdjmtAmtInYen) {
		m_strPurAdjmtAmtInYen = purAdjmtAmtInYen;
	}

	public String getM_strProcAdjustedAmtInYen() {
		return m_strProcAdjustedAmtInYen;
	}

	public void setM_strProcAdjustedAmtInYen(String procAdjustedAmtInYen) {
		m_strProcAdjustedAmtInYen = procAdjustedAmtInYen;
	}

	public String getM_strPurAdjustedAmtInYen() {
		return m_strPurAdjustedAmtInYen;
	}

	public void setM_strPurAdjustedAmtInYen(String purAdjustedAmtInYen) {
		m_strPurAdjustedAmtInYen = purAdjustedAmtInYen;
	}

	public String getM_strPartQuoteProcessInYen() {
		return m_strPartQuoteProcessInYen;
	}

	public void setM_strPartQuoteProcessInYen(String partQuoteProcessInYen) {
		m_strPartQuoteProcessInYen = partQuoteProcessInYen;
	}

	public String getM_strPartQuotePurInYen() {
		return m_strPartQuotePurInYen;
	}

	public void setM_strPartQuotePurInYen(String partQuotePurInYen) {
		m_strPartQuotePurInYen = partQuotePurInYen;
	}

	public String getM_strProcessTba() {
		return m_strProcessTba;
	}

	public void setM_strProcessTba(String processTba) {
		m_strProcessTba = processTba;
	}

	public String getM_strPurchaseTba() {
		return m_strPurchaseTba;
	}

	public void setM_strPurchaseTba(String purchaseTba) {
		m_strPurchaseTba = purchaseTba;
	}

	public String getM_strProcTbaInYen() {
		return m_strProcTbaInYen;
	}

	public void setM_strProcTbaInYen(String procTbaInYen) {
		m_strProcTbaInYen = procTbaInYen;
	}

	public String getM_strPurTbaInYen() {
		return m_strPurTbaInYen;
	}

	public void setM_strPurTbaInYen(String purTbaInYen) {
		m_strPurTbaInYen = purTbaInYen;
	}

	public String getM_strProcessEndCost() {
		return m_strProcessEndCost;
	}

	public void setM_strProcessEndCost(String processEndCost) {
		m_strProcessEndCost = processEndCost;
	}

	public String getM_strPurchaseEndCost() {
		return m_strPurchaseEndCost;
	}

	public void setM_strPurchaseEndCost(String purchaseEndCost) {
		m_strPurchaseEndCost = purchaseEndCost;
	}

	public String getM_strProcAdjmtAmt() {
		return m_strProcAdjmtAmt;
	}

	public void setM_strProcAdjmtAmt(String procAdjmtAmt) {
		m_strProcAdjmtAmt = procAdjmtAmt;
	}

	public String getM_strPurAdjmtAmt() {
		return m_strPurAdjmtAmt;
	}

	public void setM_strPurAdjmtAmt(String purAdjmtAmt) {
		m_strPurAdjmtAmt = purAdjmtAmt;
	}

	public String getM_strCostChngConfirmMsg() {
		return m_strCostChngConfirmMsg;
	}

	public void setM_strCostChngConfirmMsg(String costChngConfirmMsg) {
		m_strCostChngConfirmMsg = costChngConfirmMsg;
	}

	public List<ReviewEventCostChangesDVO> getM_lReviewEventCostChgListOrig() {
		return m_lReviewEventCostChgListOrig;
	}

	public void setM_lReviewEventCostChgListOrig(
			List<ReviewEventCostChangesDVO> reviewEventCostChgListOrig) {
		m_lReviewEventCostChgListOrig = reviewEventCostChgListOrig;
	}

	public List<ReviewEventCostChangesDVO> getM_lReviewEventPurCostChgListOrig() {
		return m_lReviewEventPurCostChgListOrig;
	}

	public void setM_lReviewEventPurCostChgListOrig(
			List<ReviewEventCostChangesDVO> reviewEventPurCostChgListOrig) {
		m_lReviewEventPurCostChgListOrig = reviewEventPurCostChgListOrig;
	}

	public String getM_strValidateActualAttachedToBudgetMessage() {
		return m_strValidateActualAttachedToBudgetMessage;
	}

	public void setM_strValidateActualAttachedToBudgetMessage(
			String validateActualAttachedToBudgetMessage) {
		m_strValidateActualAttachedToBudgetMessage = validateActualAttachedToBudgetMessage;
	}

	public String getM_strQuoteNo() {
		return m_strQuoteNo;
	}

	public void setM_strQuoteNo(String quoteNo) {
		m_strQuoteNo = quoteNo;
	}

	public boolean isPurchaseChangesModified() {
		return purchaseChangesModified;
	}

	public void setPurchaseChangesModified(boolean purchaseChangesModified) {
		this.purchaseChangesModified = purchaseChangesModified;
	}

	public List<ReviewEventCostChangesDVO> getM_lReviewEventPurCostChgListNew() {
		return m_lReviewEventPurCostChgListNew;
	}

	public void setM_lReviewEventPurCostChgListNew(
			List<ReviewEventCostChangesDVO> reviewEventPurCostChgListNew) {
		m_lReviewEventPurCostChgListNew = reviewEventPurCostChgListNew;
	}

	public boolean isProcessChangesModified() {
		return processChangesModified;
	}

	public void setProcessChangesModified(boolean processChangesModified) {
		this.processChangesModified = processChangesModified;
	}

	public String getM_strQuoteComment() {
		return m_strQuoteComment;
	}

	public void setM_strQuoteComment(String quoteComment) {
		m_strQuoteComment = quoteComment;
	}

	public void setCodes(List<SelectItem> codes) {
		this.codes = codes;
	}
	
	public List<SelectItem> getCodes(){

	   List<SelectItem> items = new ArrayList<SelectItem>();
	   List<Item> codeList = new ArrayList<Item>();
	   HashMap<String, String> map = m_hmpCostChangeCode;
	   for(Entry<String, String> codeSet : map.entrySet()){
		   Item item = new Item();
		   if(!"".equals(codeSet.getKey())){
			   	item.setLabel(codeSet.getKey().split(" - ")[0].trim());
			   	item.setValue(codeSet.getKey().split(" - ")[0].trim());
			   	item.setToolTip(codeSet.getKey().split(" - ")[1].trim());
		   }
		   SelectItem selectItem = new SelectItem(item.getLabel(), item.getValue());
		   selectItem.setDescription(item.getToolTip());
		   items.add(selectItem);
	   }
	   return items;
	}
	
	public List<SelectItem> getCodeReasons() {
		List<SelectItem> items = new ArrayList<SelectItem>();
		List<Item> codeList = new ArrayList<Item>();
		HashMap<String, String> map = m_hmpCostChangeCode;
		
		for(Entry<String, String> codeSet : map.entrySet()){
		   Item item = new Item();
		   if(!"".equals(codeSet.getKey())){
			   	item.setLabel(codeSet.getKey().split(" - ")[1].trim());
			   	item.setValue(codeSet.getKey().split(" - ")[1].trim());
			   	item.setToolTip(codeSet.getKey().split(" - ")[0].trim());
		   }
		   SelectItem selectItem = new SelectItem(item.getLabel(), item.getValue());
		   selectItem.setDescription(item.getToolTip());
		   items.add(selectItem);
		}
		return items;
	}

	public void setCodeReasons(List<SelectItem> codeReasons) {
		this.codeReasons = codeReasons;
	}

	public String getDefaultCost() {
		return defaultCost;
	}

	public String getCostChngAmtJpy() {
		return costChngAmtJpy;
	}

	public void setCostChngAmtJpy(String costChngAmtJpy) {
		this.costChngAmtJpy = costChngAmtJpy;
	}

	public boolean isM_Sp617() {
		return m_Sp617;
	}

	public void setM_Sp617(boolean sp617) {
		m_Sp617 = sp617;
	}

	public String getM_strE2AdjustedAmt() {
		return m_strE2AdjustedAmt;
	}

	public void setM_strE2AdjustedAmt(String adjustedAmt) {
		m_strE2AdjustedAmt = adjustedAmt;
	}

	public String getM_strE2AdjustedAmtInYen() {
		return m_strE2AdjustedAmtInYen;
	}

	public void setM_strE2AdjustedAmtInYen(String adjustedAmtInYen) {
		m_strE2AdjustedAmtInYen = adjustedAmtInYen;
	}

	public String getM_strNewE2CostInYen() {
		return m_strNewE2CostInYen;
	}

	public void setM_strNewE2CostInYen(String newE2CostInYen) {
		m_strNewE2CostInYen = newE2CostInYen;
	}

	public String getM_strMonthlyEndCostInYen() {
		return m_strMonthlyEndCostInYen;
	}

	public void setM_strMonthlyEndCostInYen(String monthlyEndCostInYen) {
		m_strMonthlyEndCostInYen = monthlyEndCostInYen;
	}

	public String getM_strE2TbaInYen() {
		return m_strE2TbaInYen;
	}

	public void setM_strE2TbaInYen(String tbaInYen) {
		m_strE2TbaInYen = tbaInYen;
	}

	public String getM_strE2Tba() {
		return m_strE2Tba;
	}

	public void setM_strE2Tba(String tba) {
		m_strE2Tba = tba;
	}

	public String getM_strE2AdjmtAmt() {
		return m_strE2AdjmtAmt;
	}

	public void setM_strE2AdjmtAmt(String adjmtAmt) {
		m_strE2AdjmtAmt = adjmtAmt;
	}

	public String getM_strE2AdjmtAmtInYen() {
		return m_strE2AdjmtAmtInYen;
	}

	public void setM_strE2AdjmtAmtInYen(String adjmtAmtInYen) {
		m_strE2AdjmtAmtInYen = adjmtAmtInYen;
	}

	public String getM_strCostColHeader() {
		return m_strCostColHeader;
	}

	public void setM_strCostColHeader(String costColHeader) {
		m_strCostColHeader = costColHeader;
	}

	public boolean isM_bDisableLevelSupply() {
		return m_bDisableLevelSupply;
	}

	public void setM_bDisableLevelSupply(boolean disableLevelSupply) {
		m_bDisableLevelSupply = disableLevelSupply;
	}

	public String getM_strMonthlyEndCost() {
		return m_strMonthlyEndCost;
	}

	public void setM_strMonthlyEndCost(String monthlyEndCost) {
		m_strMonthlyEndCost = monthlyEndCost;
	}

	public String getM_strBaseCost() {
		return m_strBaseCost;
	}

	public void setM_strBaseCost(String baseCost) {
		m_strBaseCost = baseCost;
	}

	public String getM_strBaseCostInYen() {
		return m_strBaseCostInYen;
	}

	public void setM_strBaseCostInYen(String baseCostInYen) {
		m_strBaseCostInYen = baseCostInYen;
	}

	public String getM_strPartQuoteProcess() {
		return m_strPartQuoteProcess;
	}

	public void setM_strPartQuoteProcess(String partQuoteProcess) {
		m_strPartQuoteProcess = partQuoteProcess;
	}

	/**
	 * @return the exRate
	 */
	public BigDecimal getExRate() {
		return exRate;
	}

	/**
	 * @param exRate the exRate to set
	 */
	public void setExRate(BigDecimal exRate) {
		this.exRate = exRate;
	}

	/**
	 * @return the fobRate
	 */
	public BigDecimal getFobRate() {
		return fobRate;
	}

	/**
	 * @param fobRate the fobRate to set
	 */
	public void setFobRate(BigDecimal fobRate) {
		this.fobRate = fobRate;
	}

	/**
	 * @return the m_strPurchaseBaseCost
	 */
	public String getM_strPurchaseBaseCost() {
		return m_strPurchaseBaseCost;
	}

	/**
	 * @param purchaseBaseCost the m_strPurchaseBaseCost to set
	 */
	public void setM_strPurchaseBaseCost(String purchaseBaseCost) {
		m_strPurchaseBaseCost = purchaseBaseCost;
	}

	/**
	 * @return the m_strPurchaseBaseCostInYen
	 */
	public String getM_strPurchaseBaseCostInYen() {
		return m_strPurchaseBaseCostInYen;
	}

	/**
	 * @param purchaseBaseCostInYen the m_strPurchaseBaseCostInYen to set
	 */
	public void setM_strPurchaseBaseCostInYen(String purchaseBaseCostInYen) {
		m_strPurchaseBaseCostInYen = purchaseBaseCostInYen;
	}

	/**
	 * @return the m_strNewProcessCost
	 */
	public String getM_strNewProcessCost() {
		return m_strNewProcessCost;
	}

	/**
	 * @param newProcessCost the m_strNewProcessCost to set
	 */
	public void setM_strNewProcessCost(String newProcessCost) {
		m_strNewProcessCost = newProcessCost;
	}

	/**
	 * @return the m_strNewPurchaseCost
	 */
	public String getM_strNewPurchaseCost() {
		return m_strNewPurchaseCost;
	}

	/**
	 * @param newPurchaseCost the m_strNewPurchaseCost to set
	 */
	public void setM_strNewPurchaseCost(String newPurchaseCost) {
		m_strNewPurchaseCost = newPurchaseCost;
	}

	/**
	 * @return the m_strPartQuotePurchase
	 */
	public String getM_strPartQuotePurchase() {
		return m_strPartQuotePurchase;
	}

	/**
	 * @param partQuotePurchase the m_strPartQuotePurchase to set
	 */
	public void setM_strPartQuotePurchase(String partQuotePurchase) {
		m_strPartQuotePurchase = partQuotePurchase;
	}

	public String getM_strOnChangeOf() {
		return m_strOnChangeOf;
	}

	public void setM_strOnChangeOf(String onChangeOf) {
		m_strOnChangeOf = onChangeOf;
	}

	public String getM_strProcBaseCostComments() {
		return m_strProcBaseCostComments;
	}

	public void setM_strProcBaseCostComments(String procBaseCostComments) {
		m_strProcBaseCostComments = procBaseCostComments;
	}

		public String getM_strEffDateErrorMsg() {
		return m_strEffDateErrorMsg;
	}

	public void setM_strEffDateErrorMsg(String effDateErrorMsg) {
		m_strEffDateErrorMsg = effDateErrorMsg;
	}
	
}

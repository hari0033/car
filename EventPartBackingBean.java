/**
 * 
 */
package com.honda.cart2.web.eventprocessing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.logging.log4j.LogManager; import org.apache.logging.log4j.Logger;
import org.primefaces.context.RequestContext;
import org.primefaces.event.TabChangeEvent;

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
import com.honda.cart2.dataaccess.eventprocessing.EventApplicationDVO;
import com.honda.cart2.dataaccess.eventprocessing.EventPartCostDVO;
import com.honda.cart2.dataaccess.eventprocessing.EventPartDVO;
import com.honda.cart2.dataaccess.eventprocessing.EventProcessingSQLIF;
import com.honda.cart2.service.eventprocessing.EventPartService;

/**
 * @author VCC49890
 *
 */
@ManagedBean(name="eventPartBackingBean")
@SessionScoped
public class EventPartBackingBean extends AbstractBackingBean{
	private static Logger logger = LogManager
	.getLogger(EventPartBackingBean.class);
	
	@ManagedProperty(value = "#{eventPartService}")
	//Service class injected
	EventPartService eventPartService;
	
	/*Filter Criteria*/
	private String m_strEventName;
	private int m_intEventRevision;
	private String m_strEventDesc;
	private String m_strEventParamName;
	private String m_strPartNo;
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
	
	/*Filter Drop downs*/
	private LinkedHashMap m_hmpEventName;
	private LinkedHashMap m_hmpEventDetail;
	private LinkedHashMap m_hmpPlantCode;
	private LinkedHashMap m_hmpProcGrp;
	private LinkedHashMap m_hmpPaymentCurr;
	private LinkedHashMap m_hmpCopyPaymentCurr;
	private LinkedHashMap m_hmpPartColor;
	private LinkedHashMap m_hmpDesignSection;
	private LinkedHashMap m_hmpCarryExclusive;
	private LinkedHashMap m_hmpCostCategory;
	
	/* Search List */
	private ArrayList<EventPartDVO> m_eventPartList;
	
	/* Selection */
	private EventPartDVO m_selectedPart;
	private EventApplicationDVO m_selectedApp;
	private EventPartCostDVO m_selectedCost;
	private EventPartDVO m_oldEventPart;
	private EventPartDVO m_addUpdateEventPart;
	private EventPartDVO m_copyFromPart;
	private EventPartDVO m_copyToPart;
	
	
	/* Rendering properties*/
	private Boolean m_boolisAdd;
	private boolean m_boolSecurityCheck = true;
	private boolean m_boolIsEventPartEditable = true;
	private boolean m_boolIsPartAppEditable = true;
	private boolean m_boolIsPartCostEditable = true;
	private boolean m_isPartCostBtnEnabled ; 
	private boolean m_boolIsChanged ;
	private boolean m_boolIsCostChanged;
	
	/* Tab Index */
	private Integer tabActiveIndex;
	
	private HashMap<String , Boolean> checkFlagMap;
	
	private List<EventApplicationDVO> m_eventAppFromList;
	private EventApplicationDVO m_selectedAppFrom;
	private List<EventApplicationDVO> m_eventAppToList;
	private EventApplicationDVO m_selectedAppTo;
	
	private List<EventPartCostDVO> m_eventPartCostFromList;
	private EventPartCostDVO m_selectedPartCostFrom;
	private List<EventPartCostDVO> m_eventPartCostToList;
	private EventPartCostDVO m_selectedPartCostTo;
	
	private PartLookupDVO m_partLookupSearchDVO;
	private List<PartLookupDVO> m_partLookupList;
	private PartLookupDVO m_selectedPartLookupDVO;
	
	private SupplierLookupDVO m_supplierLookupSearchDVO;
	private List<SupplierLookupDVO> m_supplierLookupList;
	private SupplierLookupDVO m_selectedSupplierLookupDVO;
	
	private String m_strConfirmationMsg;
	private String m_strConfirmationMsgUpd;
	private String m_strConfirmationMsgDel;
	private String m_strConfirmationMsgCpy;
	private String m_strConfirmationMsgAddAct;
	private String m_strConfirmationMsgUpdAct;
	private String m_strConfirmationMsgUpdApp;
	private String m_strConfirmationMsgUpdCst;
	private FacesMessage m_displayMessage;
	private String m_strActionType;
	private String m_strButtonName;
	private int m_intCopyTabIndex;
	
	//Phase 2
	private boolean m_bolIsSupply;
	private ArrayList<EventPartDVO> m_eventPartListFinal;
	private String m_strValidateActualAttachedToBudgetMessage;
	/**
	 * 
	 */
	public EventPartBackingBean() {
		logger.debug("\nInside EventPartBackingBean");
		clearManagedBeansFromSession("eventPartBackingBean");
		getFilterValues();
	}
	
	private void getFilterValues() {
		HashMap<String, String> sessionFilterMap = getFilterMapFromSession(ApplicationConstantsIF.SESSIONKEY.SESSION_FILTER_PARAM_EVENT_PROCESSING);
		
		m_strEventName = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_REV_DISPLAY_NAME));
		m_strEventParamName = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_NAME));
		m_intEventRevision = (null == sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_REV) ? 0 
				: Integer.parseInt(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_REV)));
		
		m_strEventType = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_TYPE));
		m_strEventDesc = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_DESC));
		m_strPartNo = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.PART_NUM));
		m_strSupplierNumber = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.SUPPLIER_NUM));
		m_strPmtCurrCode = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.PMT_CURRENCY));
		m_strRptingCurrCode = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.RPT_CURRENCY));
		m_strDesignSec = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.DESIGN_SECTION));
		m_strProcGrp = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.PROC_GROUP));
		m_strCarryExc = Utility.convertNullToBlank(sessionFilterMap.get(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.CARRY_EXCLUSIVE));
	}

	@PostConstruct
	public void eventPartSearchInit(){
		logger.debug("\n Entering eventPartSearchInit() ");
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		AbstractDVO abstractDVO = new AbstractDVO();
		List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
		LinkedHashMap<Object , Object> allDetailMap = new LinkedHashMap<Object, Object>();
		
		/* Project Id:- PR03601
		 * Changes Done: Parameters set for POPULATE_AVAIALBLE_ACTUAL_EVENT and POPULATE_AVAIALBLE_BUDGET_EVENT queries making event role dependent
		 */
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
                  eventNameDdQuery = EventProcessingSQLIF.EVENT_NAME_DD_ALL_EVENTS + EventProcessingSQLIF.EVENT_NAME_DD_WHERE_CLAUSE_OTHER_ROLES +EventProcessingSQLIF.EVENT_NAME_DD_ORDER_BY_CLAUSE;
                  
                  eventRoleParam = new Object[5];
                  eventRoleParam[0]="%ACT";
                  eventRoleParam[1]="%AUT";
                  eventRoleParam[2]="%PSP";
                  eventRoleParam[3] = "%E2%";
                  eventRoleParam[4] = "%MEX%";
            }
        }
		DropdownDVO obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.EVENT_NAME_DROPDOWN,
				  eventNameDdQuery,
				  ApplicationConstantsIF.APP_CONSTANTS.EVENT_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.EVENT_COLUMN, eventRoleParam, true);
		inList.add(obj);
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.PLANT_CODE_DROPDOWN,
				  EventProcessingSQLIF.PLANT_CODE_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_DESC_TEXT_COLUMN,null);
		inList.add(obj);
		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.CURRENCY_DROPDOWN,
				  EventProcessingSQLIF.PAYMENT_CURR_DD,
				  ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN,
				  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN ,null);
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
		
		abstractDVO.setObject(inList);
		requestDVO.setM_abstractDVO(abstractDVO);
		try{
			responseDVO = eventPartService.populateDropdown(requestDVO);
			LinkedHashMap<String,LinkedHashMap<Object,Object>> outMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
			m_hmpPlantCode = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.PLANT_CODE_DROPDOWN);
			m_hmpPaymentCurr = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.CURRENCY_DROPDOWN);
			m_hmpProcGrp = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.PROC_GROUP_DROPDOWN);
			m_hmpDesignSection = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.DESIGN_SEC_DROPDOWN);
			m_hmpCarryExclusive = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.CARRY_EXCLUSIVE_DROPDOWN);
			allDetailMap = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_NAME_DROPDOWN);
			m_hmpEventDetail = (LinkedHashMap) allDetailMap.get(ApplicationConstantsIF.APP_CONSTANTS.ADDITIONAL_DETAIL_MAP);
			m_hmpEventName = (LinkedHashMap) allDetailMap.get(ApplicationConstantsIF.APP_CONSTANTS.DROPDOWN_MAP);
			m_strRptingCurrCode = "USD";
			m_strPmtCurrCode = "USD";
			m_isPartCostBtnEnabled = true;
			onEventChange();
			onPartNoChange();
			onSupplierNoChange();
			setFieldFocus("searchEventPartForm:formFocusID","searchEventPartForm:eventName");
		} catch(ApplicationException appExce){
			handleApplicationException(appExce);
		}
		logger.debug("\n Exiting eventPartSearchInit() ");
	}
	
	public void onPageload(){
		logger.debug("\n Entering onPageload() ");
		if(null != m_displayMessage)
			FacesContext.getCurrentInstance().addMessage("messages", m_displayMessage);
		m_displayMessage = null;
		logger.debug("\n Exiting onPageload() ");
	}
	
	/**
	 * @param filterValueMap
	 * @param eventPartDVO
	 */
	private void setFilterValues(HashMap<String, String> filterValueMap,
			EventPartDVO eventPartDVO) {
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_REV_DISPLAY_NAME, m_strEventName);
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_NAME, eventPartDVO.getM_strEventName());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_REV, String.valueOf(eventPartDVO.getM_intRevNum()));
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_TYPE, eventPartDVO.getM_strEventType());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.EVENT_DESC, eventPartDVO.getM_strEventDesc());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.PART_NUM, eventPartDVO.getM_strPartNumber());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.SUPPLIER_NUM, eventPartDVO.getM_strSupplierNo());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.PMT_CURRENCY, eventPartDVO.getM_strPmtCurr());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.RPT_CURRENCY, eventPartDVO.getM_strRptCurr());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.DESIGN_SECTION, eventPartDVO.getM_strPartSectCode());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.PROC_GROUP, eventPartDVO.getM_strProcGroup());
		filterValueMap.put(ApplicationConstantsIF.MODULE_FILTER_CONSTANTS.CARRY_EXCLUSIVE, eventPartDVO.getM_strCarryExcl());
	}
	
	/*
	 * This method is called when Reset button is clicked
	 * This will clear all the form input
	 */
	public void resetForm(){
		logger.debug("\n Entering resetForm() ");
		m_strEventName = "";
		m_intEventRevision = -1;
		m_strEventDesc = "";
		m_strEventType = "";
		m_strEventParamName = "";
		m_strPartNo = "";
		m_strProcGrp = "";
		m_strPartColor = "";
		m_strCostCategory = "";
		m_strPlantCode = "";
		m_strSupplierNumber = "";
		m_strSupplierName = "";
		m_strRptingCurrCode = "USD";
		m_strPmtCurrCode = "USD";
		m_strDesignSec = "";
		m_strCarryExc = "";
		m_boolNoApp = false;
		m_boolNoCost= false;
		m_boolNoInvest = false;
		
		m_eventPartList = new ArrayList<EventPartDVO>();
		m_selectedPart = new EventPartDVO();
		m_selectedApp = new EventApplicationDVO();
		m_selectedCost = new EventPartCostDVO();
		m_oldEventPart = new EventPartDVO();
		m_addUpdateEventPart = new EventPartDVO();
		m_copyFromPart = new EventPartDVO();
		m_copyToPart = new EventPartDVO();
		checkFlagMap = new LinkedHashMap<String, Boolean>();
		
		m_boolisAdd = null;
		m_boolSecurityCheck = true;
		m_boolIsEventPartEditable = true;
		m_boolIsPartAppEditable = true;
		m_boolIsPartCostEditable = true;
		m_isPartCostBtnEnabled = true;
		m_boolIsChanged = false;
		m_boolIsCostChanged = false;
		
		m_displayMessage = null;
		m_strActionType = null;
		
		clearSessionFilterValues(ApplicationConstantsIF.SESSIONKEY.SESSION_FILTER_PARAM_EVENT_PROCESSING);
		logger.debug("\n Exiting resetForm() ");
	}
	
	public void changePartNumber(){
		//Method to Change the Proc Group/Carry/exclusive of other rowa of same part number
		for(EventPartDVO changePartNumber:m_eventPartList){
			if(changePartNumber.getM_strPartNumber().equalsIgnoreCase(m_selectedPart.getM_strPartNumber())){
				changePartNumber.setM_strCarryExcl(m_selectedPart.getM_strCarryExcl());
				changePartNumber.setM_strProcGroup(m_selectedPart.getM_strProcGroup());
			}
		}
		RequestContext.getCurrentInstance().update("searchEventPartForm:eventPartsTable");
	}
	
	/**
	 * This method is used to refresh the java object 'm_selectedPart' in order to have allowEdit() method work as expected.
	 */
	public void onRowSelectSelectedPart(){
		logger.debug("onRowSelectSelectedPart");
	}
	
	public void allowEdit(){
		m_boolIsChanged = true;
		m_selectedPart.setM_boolRowEdited(true);
	}
	
	public void allowCostApply(){
		m_boolIsCostChanged = true;
	}
	
	public void onEventChange(){
		logger.debug("\n Entering onEventChange() ");
		m_isPartCostBtnEnabled = false;
		if(null != m_strEventName && !m_strEventName.trim().isEmpty() && null != m_hmpEventDetail.get(m_strEventName)){
			HashMap<String , Object> eventDetailMap = (HashMap<String, Object>) m_hmpEventDetail.get(m_strEventName);
			m_strEventParamName = (String) eventDetailMap.get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_NAME_COLUMN);
			m_strEventDesc = (String) eventDetailMap.get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_TEXT_COLUMN);
			BigDecimal eventNoDec = (BigDecimal) eventDetailMap.get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_REV_NO_COLUMN);
			m_intEventRevision = eventNoDec.intValue();
			m_strEventType = (String) eventDetailMap.get(ApplicationConstantsIF.APP_CONSTANTS.PH_CMS_ITEM_CODE_COLUMN);
			
			if(!getFieldLevelSecurityOK("PH_CMS_ITEM_CODE" , m_strEventType , "")){
				m_boolSecurityCheck = false;
				m_boolIsEventPartEditable = false;
				m_isPartCostBtnEnabled = false;
			} else {
				if(null != m_strEventType && ApplicationConstantsIF.APP_CONSTANTS.NEW_MODEL_EVENT_TYPE.equalsIgnoreCase(m_strEventType)){
					m_isPartCostBtnEnabled = true;
				} else {
					m_isPartCostBtnEnabled = false;
				}
				m_boolSecurityCheck = true;
				m_boolIsEventPartEditable = true;
			}
		} else {
			m_strEventParamName = m_strEventName;
			m_strEventDesc = null;
			m_intEventRevision = -1;
			m_strEventType = null;
			m_isPartCostBtnEnabled = false;
		}
		logger.debug("\n Exiting onEventChange() ");
	}
	
	private boolean getFieldLevelSecurityOK(String codeDesc , String code , String plant) {
		logger.debug("\n Entering getFieldLevelSecurityOK() ");
		boolean isValid = true;
		String securityValue = null;
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		HashMapDVO hmapDVO = new HashMapDVO();
		HashMap hmap = new HashMap();
	    try {
	    	hmap.put(ApplicationConstantsIF.HMAP_KEY.CODE_DESC, codeDesc);
	    	hmap.put(ApplicationConstantsIF.HMAP_KEY.CODE, code);
	    	hmap.put(ApplicationConstantsIF.HMAP_KEY.PLANT, plant);
	    	hmapDVO.setM_hmpMap(hmap);
	    	requestDVO.setM_abstractDVO(hmapDVO);
	    	requestDVO.setM_userInfoDVO(getM_userInfoDVO());
	    	//****Commented as not required****
	    	
		} 
	    catch (Exception e) {
			handleSystemException(e, "");
		}
		logger.debug("\n Exiting getFieldLevelSecurityOK() ");
		return isValid;
	}
	
	public void findEventPartList(boolean isSelectFirst){
		logger.debug("\n Entering findEventPartList() ");
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		HashMapDVO hmapDVO = null;
		HashMap hmap = new HashMap();
		String returnMessage = null;
		if((m_strEventParamName==null||(m_strEventParamName!=null&&m_strEventParamName.trim().isEmpty()))&&
				m_strEventName!=null && !m_strEventName.trim().isEmpty()){
			onEventChange();
		}
		HashMap<String , String> filterValueMap = new HashMap<String, String>();
		EventPartDVO eventPartDVO = new EventPartDVO();
		m_eventPartListFinal=new ArrayList<EventPartDVO>();
		eventPartDVO.setM_strEventName(m_strEventParamName);
		eventPartDVO.setM_strEventType(m_strEventType);
		eventPartDVO.setM_strEventDesc(m_strEventDesc);
		eventPartDVO.setM_intRevNum(m_intEventRevision);
		eventPartDVO.setM_strProcGroup(m_strProcGrp);
		eventPartDVO.setM_strPartSectCode(m_strDesignSec);
		eventPartDVO.setM_strSupplierNo((null !=m_strSupplierNumber? m_strSupplierNumber : ""));
		eventPartDVO.setM_strPartNumber((null !=m_strPartNo? m_strPartNo : ""));
		eventPartDVO.setM_strPmtCurr((null !=m_strPmtCurrCode? m_strPmtCurrCode : ""));
		eventPartDVO.setM_strRptCurr((null !=m_strRptingCurrCode? m_strRptingCurrCode : ""));
		eventPartDVO.setM_strPlantCode(m_strPlantCode);
		eventPartDVO.setM_strCarryExcl(m_strCarryExc);
		eventPartDVO.setM_boolViewAppsFlag(m_boolNoApp);
		eventPartDVO.setM_boolViewCostFlag(m_boolNoCost);
		eventPartDVO.setM_boolViewInvestFlag(m_boolNoInvest);
		eventPartDVO.setM_bolIsSupply(m_bolIsSupply);
		
		setFilterValues(filterValueMap, eventPartDVO);
		setSessionFilterValues(ApplicationConstantsIF.SESSIONKEY.SESSION_FILTER_PARAM_EVENT_PROCESSING , filterValueMap);
		
		requestDVO.setM_abstractDVO(eventPartDVO);
		requestDVO.setM_userInfoDVO(getM_userInfoDVO());
	    
	    try {
	    	onSupplierNoChange();
	    	if(validateEventPartSearch(eventPartDVO)){
	    		responseDVO = eventPartService.findEventPartList(requestDVO);
	    		if(null != responseDVO){
    				hmapDVO = (HashMapDVO) responseDVO.getM_abstractDVO();
    				hmap = hmapDVO.getM_hmpMap();
    				returnMessage = (String) ((null != hmap.get(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE)) ?
    						hmap.get(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE) : "");
	    			if(null != returnMessage && !returnMessage.trim().isEmpty())
	    				addMessage(FacesMessage.SEVERITY_ERROR, returnMessage , null, null);
	    			
		    		m_eventPartList = (ArrayList<EventPartDVO>) hmap.get(ApplicationConstantsIF.HMAP_KEY.EVENT_PART_LIST);
		    		if(null != m_eventPartList && !m_eventPartList.isEmpty()){
		    			for(EventPartDVO event:m_eventPartList){
		    				if(event.getM_strIsSupply()!=null&&event.getM_strIsSupply().equalsIgnoreCase("Y"))
		    					event.setM_bolIsSupply(true);
		    				else
		    					event.setM_bolIsSupply(false);
		    				//To get the selected part on First Position
		    				if(m_strPartNo.length()>5){
		    					if(event.getM_strPartNumber().trim().equalsIgnoreCase(m_strPartNo.trim())){
		    						m_eventPartList.remove(event);
		    						m_eventPartListFinal.add(event);
		    						break;
		    					}
		    				}
		    			}
		    			m_eventPartListFinal.addAll(m_eventPartList);
		    			m_eventPartList.clear();
		    			m_eventPartList.addAll(m_eventPartListFinal);
		    		}
		    		if(isSelectFirst && null != m_eventPartList && !m_eventPartList.isEmpty() ){
		    			m_selectedPart = m_eventPartList.get(0);
		    		}
		    		checkFlagMap = (HashMap<String, Boolean>) hmap.get(ApplicationConstantsIF.HMAP_KEY.FREEZE_CHECK_FLAGS);
		    		if(null != checkFlagMap && !checkFlagMap.isEmpty()){
		    			Boolean eventFlag = checkFlagMap.get(ApplicationConstantsIF.HMAP_KEY.ENTIRE_EVENT_FLAG);
		    			if(null != eventFlag && eventFlag)
		    				m_boolIsEventPartEditable = false;
		    			else
		    				m_boolIsEventPartEditable = true;
		    		}
	    		}
	    		resetDataGrid("searchEventPartForm:eventPartsTable");
	    		m_boolIsChanged = false;
	    	}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}   
		logger.debug("\n Exiting findEventPartList() ");
	}

	private boolean validateEventPartSearch(EventPartDVO eventPartDVO) {
		logger.debug("\n Entering validateEventPartSearch() ");
		boolean isvalid = false;
		if(null != eventPartDVO.getM_strEventName() && !eventPartDVO.getM_strEventName().trim().isEmpty() ){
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
		logger.debug("\n Exiting validateEventPartSearch() ");
		return isvalid;
	}

	public String addUpdateEventPart(String actionType){
		logger.debug("\n Entering addUpdateEventPart() ");
		boolean isSuccess = false;
		String returnMessage = null;
		String returnPage = null;
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		HashMap hmap = new HashMap();
		HashMapDVO hmapDVO = new HashMapDVO();
		Boolean entireEventFlag= false;
	    try {
	    		if(null != checkFlagMap && !checkFlagMap.isEmpty()){
	    			entireEventFlag = checkFlagMap.get(ApplicationConstantsIF.HMAP_KEY.ENTIRE_EVENT_FLAG);
	    		}
				if(null != entireEventFlag && entireEventFlag){
					m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, "Event Freezed" , null);
					findEventPartList(false);
					returnPage = "searchEventParts?faces-redirect=true";
				}
				else if(!m_boolSecurityCheck){
					m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, "Update Access Denied" , null);
					findEventPartList(false);
					returnPage = "searchEventParts?faces-redirect=true";
				} else {
					m_addUpdateEventPart.setM_strPartColor(Utility.convertNullToBlank(m_addUpdateEventPart.getM_strPartColor()));
		    		hmap.put(ApplicationConstantsIF.HMAP_KEY.IS_ADD, m_boolisAdd);
	    			hmap.put(ApplicationConstantsIF.HMAP_KEY.SELECTED_EVENT_PART_DVO, m_addUpdateEventPart);
	    			hmap.put(ApplicationConstantsIF.HMAP_KEY.NEW_EVENT_PART_DVO, m_addUpdateEventPart);
	    			hmap.put(ApplicationConstantsIF.HMAP_KEY.OLD_EVENT_PART_DVO, m_oldEventPart);
	    			hmapDVO.setM_hmpMap(hmap);
	    			requestDVO.setM_abstractDVO(hmapDVO);
	    			requestDVO.setM_userInfoDVO(getM_userInfoDVO());
	    			responseDVO = eventPartService.addUpdateEventPart(requestDVO);
	    			if(null != responseDVO){
	    				hmapDVO = new HashMapDVO();
	    				hmap = new HashMap();
	    				hmapDVO = (HashMapDVO) responseDVO.getM_abstractDVO();
	    				hmap = hmapDVO.getM_hmpMap();
	    				isSuccess = ((Boolean)hmap.get(ApplicationConstantsIF.APP_CONSTANTS.IS_SUCCESS)).booleanValue();
	    				returnMessage = (String) ((null != hmap.get(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE)) ?
	    						hmap.get(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE) : "");
	    			}
		    		if(isSuccess){
		    			if(m_boolisAdd){
		    				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_INFO, "Record added succesfully" , null);
		    			} else {
		    				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_INFO, "Record updated succesfully" , null);
		    			}
		    			m_selectedPart = setFromToPart(m_addUpdateEventPart, m_selectedPart);
    					m_oldEventPart = setFromToPart(m_addUpdateEventPart, m_oldEventPart);
    					if("OK".equalsIgnoreCase(actionType)){

    						findEventPartList(true);
		    				returnPage = "searchEventParts?faces-redirect=true";
	    				} else {
	    					findEventPartList(false);
	    					fetchEventPartDetails(false);
	    					if(null != m_eventPartList && !m_eventPartList.isEmpty() && !m_eventPartList.contains(m_addUpdateEventPart)){
	    						m_eventPartList.add(0, m_addUpdateEventPart);
	    					}
	    					m_selectedPart = setFromToPart(m_addUpdateEventPart, m_selectedPart);
	    					m_oldEventPart = setFromToPart(m_addUpdateEventPart, m_oldEventPart);
		    				returnPage = "maintainEventPart?faces-redirect=true";
	    				}
		    		} else {
		    			if(m_boolisAdd){
		    				addMessage(FacesMessage.SEVERITY_ERROR, "Unable to add the record" , null, null);
		    			} else {
		    				addMessage(FacesMessage.SEVERITY_ERROR, "Unable to update the record" , null, null);
		    			}
		    			addMessage(FacesMessage.SEVERITY_ERROR, returnMessage , null, null);
		    		}
				}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}
		logger.debug("\n Exiting addUpdateEventPart() ");
		return returnPage;
	}
	
	public void createNewPart(){
		logger.debug("\n Entering createNewPart() ");
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		HashMapDVO hmapDVO = new HashMapDVO();
		HashMap hmap = new HashMap();
		boolean isSuccess = false;
		String returnMessage = null;
		if(null != m_partLookupSearchDVO 
				&& null != m_partLookupSearchDVO.getM_strPartNo() && !m_partLookupSearchDVO.getM_strPartNo().isEmpty()){
			try{
				requestDVO.setM_abstractDVO(m_partLookupSearchDVO);
				requestDVO.setM_userInfoDVO(getM_userInfoDVO());
				isSuccess = eventPartService.createNewPart(requestDVO);
	    		if(isSuccess){
	    			m_selectedPartLookupDVO = new PartLookupDVO();
	    			m_selectedPartLookupDVO.setM_strPartName(m_partLookupSearchDVO.getM_strPartName());
	    			m_selectedPartLookupDVO.setM_strPartNo(m_partLookupSearchDVO.getM_strPartNo());
	    			selectPartFromLookup();
	    			addMessage(FacesMessage.SEVERITY_INFO, "New Part added succesfully" , null , "maintainEventPartForm:messages" );
	    			RequestContext.getCurrentInstance().execute("PF('addPartDialog').hide()");
	    			m_partLookupSearchDVO = new PartLookupDVO();
	    			m_selectedPartLookupDVO = new PartLookupDVO();
	    		} else {
	    			addMessage(FacesMessage.SEVERITY_ERROR, "Unable to add the part", null , "addPartDialogForm:addPartMessages" );
	    			addMessage(FacesMessage.SEVERITY_ERROR, returnMessage, null , "addPartDialogForm:addPartMessages" );
	    		}
			} catch(ApplicationException appex){
				handleApplicationException(appex);
			}
		} else{
			addMessage(FacesMessage.SEVERITY_WARN, "Please enter Part No", null, "addPartDialogForm:addPartMessages");
		}
		logger.debug("\n Exiting createNewPart() ");
	}
	
	private boolean validateEventPartAddUpdate() {
		logger.debug("\n Entering validateEventPartAddUpdate() ");
		if(null != m_addUpdateEventPart){
			if(null == m_addUpdateEventPart.getM_strPartNumber() || m_addUpdateEventPart.getM_strPartNumber().trim().isEmpty()){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Part Number is required" , null);
				return false;
			} else if(!validatePart(Utility.trimStringValue(Utility.convertNullToBlank(m_addUpdateEventPart.getM_strPartNumber()))) 
					&& !validateEventNewPart(Utility.trimStringValue(Utility.convertNullToBlank(m_addUpdateEventPart.getM_strPartNumber())))){
				m_partLookupSearchDVO = new PartLookupDVO();
				m_selectedPartLookupDVO = new PartLookupDVO();
				m_partLookupSearchDVO.setM_strPartNo(m_addUpdateEventPart.getM_strPartNumber());
				RequestContext.getCurrentInstance().update("addPartDialog");
				RequestContext.getCurrentInstance().execute("PF('confirmDialogAddPart').show();");
				return false;
			} 
			if(null != m_addUpdateEventPart.getM_strPartColor() && !m_addUpdateEventPart.getM_strPartColor().trim().isEmpty()){
				if(!m_hmpPartColor.containsValue(m_addUpdateEventPart.getM_strPartColor())){
					m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Part Color Code is invalid" , null);
					return false;
				}
			}
			if(null == m_addUpdateEventPart.getM_strSupplierNo() || m_addUpdateEventPart.getM_strSupplierNo().trim().isEmpty()){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Supplier Number is required" , null);
				return false;
			} else if(!validateSupplier(Utility.trimStringValue(Utility.convertNullToBlank(m_addUpdateEventPart.getM_strSupplierNo())))){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Supplier Number is invalid" , null);
				return false;
			} 
			if(null == m_addUpdateEventPart.getM_strCarryExcl() || m_addUpdateEventPart.getM_strCarryExcl().trim().isEmpty()){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Carryover/Exclusive code is required" , null);
				return false;
			} else if(null != m_addUpdateEventPart.getM_strCarryExcl() && !m_addUpdateEventPart.getM_strCarryExcl().trim().isEmpty()){
				if(!m_hmpCarryExclusive.containsValue(m_addUpdateEventPart.getM_strCarryExcl())){
					m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Carryover/Exclusive code is invalid" , null);
					return false;
				}
			} 
			if(null == m_addUpdateEventPart.getM_strProcGroup() || m_addUpdateEventPart.getM_strProcGroup().trim().isEmpty()){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Procurement Group is required" , null);
				return false;
			} else if(null != m_addUpdateEventPart.getM_strProcGroup() && !m_addUpdateEventPart.getM_strProcGroup().trim().isEmpty()){
				if(!m_hmpProcGrp.containsValue(m_addUpdateEventPart.getM_strProcGroup())){
					m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Procurement Group code is invalid" , null);
					return false;
				}
			}
		} else {
			return false;
		}
		logger.debug("\n Exiting validateEventPartAddUpdate() ");
		return true;
	}
	
	private boolean validateSupplier(String supplierNo) {
		logger.debug("\n Entering validateSupplier() ");
		boolean isValid = false;
	    try {
	    	String supplierName = eventPartService.getSupplier(supplierNo);
	    	if(null != supplierName && !supplierName.trim().isEmpty())
	    		isValid = true;
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}
		logger.debug("\n Exiting validateSupplier() ");
		return isValid;
	}

	private boolean validateEventNewPart(String partNo) {
		logger.debug("\n Entering validateEventNewPart() ");
		boolean isValid = false;
	    try {
	    	String partName = eventPartService.getEventNewPart(partNo);
	    	if(null != partName)
	    		isValid = true;
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}
		logger.debug("\n Exiting validateEventNewPart() ");
		return isValid;
	}

	private boolean validatePart(String partNo) {
		logger.debug("\n Entering validatePart() ");
		boolean isValid = false;
	    try {
	    	String partName = eventPartService.getPart(partNo);
	    	if(null != partName)
	    		isValid = true;
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}
		logger.debug("\n Exiting validatePart() ");
		return isValid;
	}

	public void updateEventPartList(){
		logger.debug("\n Entering updateEventPartList() ");
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		AbstractDVO absDVO = new AbstractDVO();
		StringBuffer errorRecords = new StringBuffer();
		ListDVO listDVO = new ListDVO();
		listDVO.setList(m_eventPartList);
		requestDVO.setM_abstractDVO(listDVO);
		requestDVO.setM_userInfoDVO(getM_userInfoDVO());
	    try {
	    	responseDVO = eventPartService.updateEventPartList(requestDVO);
	    	absDVO = responseDVO.getM_abstractDVO();
	    	errorRecords = (StringBuffer) absDVO.getObject();
    		if(0 == errorRecords.length()){
    			addMessage(FacesMessage.SEVERITY_INFO, "Updated successfully" , null, null);
    		} else {
    			addMessage(FacesMessage.SEVERITY_ERROR, "Unable to update the record" , null, null);
    			addMessage(FacesMessage.SEVERITY_ERROR, "Unable to save record :"+errorRecords , null, null);
    		}
    		findEventPartList(false);
    		if(null != m_eventPartList && !m_eventPartList.isEmpty() && !m_eventPartList.contains(m_selectedPart)){
    			m_selectedPart = m_eventPartList.get(0);
    		}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}
		logger.debug("\n Exiting updateEventPartList() ");
	}
	
	public String deleteEventPart(){
		logger.debug("\n Entering deleteEventPart() ");
		boolean isSuccess = false;
		String returnPage = null , returnMessage = null;
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = new ResponseDVO();
		requestDVO.setM_abstractDVO(m_selectedPart);
		requestDVO.setM_userInfoDVO(getM_userInfoDVO());
		HashMapDVO hmapDVO = new HashMapDVO();
		HashMap hmap = new HashMap();
	    try {
	    		m_selectedPart.setM_strPartColor( (null != m_selectedPart.getM_strPartColor()) ?
	    				m_selectedPart.getM_strPartColor().trim() : "");
	    		responseDVO = eventPartService.deleteEventPart(requestDVO);
	    		if(null != responseDVO){
    				hmapDVO = (HashMapDVO) responseDVO.getM_abstractDVO();
    				hmap = hmapDVO.getM_hmpMap();
    				isSuccess = ((Boolean)hmap.get(ApplicationConstantsIF.APP_CONSTANTS.IS_SUCCESS)).booleanValue();
    				returnMessage = (String) ((null != hmap.get(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE)) ?
    						hmap.get(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE) : "");
    			}
	    		isSuccess = true;//OR check if message starts with "FCS602P REC NOT FOUND ON" 
	    		if(isSuccess){
	    			m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_INFO, "Deleted successfully" , null);
	    			findEventPartList(true);
	    			returnPage = "searchEventParts?faces-redirect=true";
	    		} else {
	    			addMessage(FacesMessage.SEVERITY_ERROR, "Unable to delete the record" , null, null);
	    			addMessage(FacesMessage.SEVERITY_ERROR, returnMessage , null, null);
	    		}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		} 
		logger.debug("\n Exiting deleteEventPart() ");
		return returnPage;
	}
	
	private boolean validateDeleteEventPart(){
		logger.debug("\n Entering validateDeleteEventPart() ");
		boolean isValid = false;
		if(null != m_selectedPart && null != m_selectedPart.getM_strEventName()
    			&& null != m_selectedPart.getM_strPartNumber() && null != m_selectedPart.getM_strSupplierNo()){
			isValid = true;
		} else {
			isValid = false;
    		addMessage(FacesMessage.SEVERITY_WARN, "Please select a record to delete" , null, null);
    	}
		logger.debug("\n Entering validateDeleteEventPart() ");
		return isValid;
	}
	
	Boolean isFocusValid = true;
	public void rowSelectFetchEventPartDetails(){
		isFocusValid = false;
		fetchEventPartDetails(null);
	}
	
	public void fetchEventPartDetails(Boolean isAddAction){
		logger.debug("\n Entering fetchEventPartDetails() ");
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
	    AbstractDVO abstractDVO = new AbstractDVO();
	    List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
	    HashMapDVO hmapDVO = new HashMapDVO();
	    HashMap hmap = new HashMap();
	    Boolean entireEventFlag = false , allAppFlag = false , baseCostFlag = false ;
	    boolean oldViewAppCostFlag = null != m_addUpdateEventPart ?  m_addUpdateEventPart.isM_boolViewAppCost(): true;
	    try {
	    	m_boolisAdd = null == isAddAction ? m_boolisAdd : isAddAction ;
	    	m_oldEventPart = setFromToPart(m_selectedPart , m_oldEventPart); 
	    	if(m_boolisAdd ){
	    		m_addUpdateEventPart = new EventPartDVO();
	    		m_addUpdateEventPart.setM_strEventName(m_strEventParamName);
	    		m_addUpdateEventPart.setM_intRevNum(m_intEventRevision);
	    		m_addUpdateEventPart.setM_strEventDesc(m_strEventDesc);
	    		m_addUpdateEventPart.setM_strEventType(m_strEventType);
	    		m_addUpdateEventPart.setM_arlEventApps(new ArrayList<EventApplicationDVO>());
	    		m_addUpdateEventPart.setM_arlEventPartCosts(new ArrayList<EventPartCostDVO>());
	    		m_addUpdateEventPart.setM_strAmortVolume("0");
	    		m_addUpdateEventPart.setM_intInvestCostCode(0);
	    		m_addUpdateEventPart.setM_intPartAddCode(0);
	    		m_addUpdateEventPart.setM_strCarryExcl("");
	    		m_addUpdateEventPart.setM_strDCLevel("");
	    		m_addUpdateEventPart.setM_strPartColor("");
	    		m_addUpdateEventPart.setM_strPartName("");
	    		m_addUpdateEventPart.setM_strPartNumber("");
	    		m_addUpdateEventPart.setM_strPartSectCode("");
	    		m_addUpdateEventPart.setM_strPlantCode("");
	    		m_addUpdateEventPart.setM_strPmtCurr("USD");
	    		m_addUpdateEventPart.setM_strProcGroup("");
	    		m_addUpdateEventPart.setM_strRptCurr("USD");
	    		m_addUpdateEventPart.setM_strSupplierName("");
	    		m_addUpdateEventPart.setM_strSupplierNo("");
	    		m_addUpdateEventPart.setM_boolViewAppCost(true);
	    	}
	    	if(validateSelectedEventPart(m_boolisAdd ? m_addUpdateEventPart : m_selectedPart)){
	    		//Change for PSCC-5467 start
	    		String partNo = m_strPartNo;
	    		Object[] params = new Object[] { partNo, partNo }; 
	    		DropdownDVO obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.PART_COLOR_DROPDOWN,
	    				  EventProcessingSQLIF.PART_COLOR_DETAILS,
	    				  ApplicationConstantsIF.APP_CONSTANTS.PART_COLOR_CODE_COLUMN,
	    				  ApplicationConstantsIF.APP_CONSTANTS.PART_COLOR_CODE_COLUMN, params, false);//Change for PSCC-5467 end
	    		inList.add(obj);
				abstractDVO.setObject(inList);
	    		requestDVO.setM_abstractDVO(abstractDVO);
    			responseDVO = eventPartService.populateDropdown(requestDVO);
    			LinkedHashMap<String,LinkedHashMap<Object,Object>> outMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
    			m_hmpPartColor = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.PART_COLOR_DROPDOWN);
    			hmap.put(ApplicationConstantsIF.HMAP_KEY.IS_ADD, m_boolisAdd);
    			hmap.put(ApplicationConstantsIF.HMAP_KEY.SELECTED_EVENT_PART_DVO, m_boolisAdd ? m_addUpdateEventPart : m_selectedPart);
    			hmapDVO.setM_hmpMap(hmap);
    			requestDVO.setM_abstractDVO(hmapDVO);
    			requestDVO.setM_userInfoDVO(getM_userInfoDVO());
				responseDVO = eventPartService.fetchEventPartDetails(requestDVO);
				m_addUpdateEventPart = (EventPartDVO) responseDVO.getM_abstractDVO();
				if(!m_boolisAdd){
					m_addUpdateEventPart.setM_strCarryExcl(Utility.convertNullToBlank(m_addUpdateEventPart.getM_strCarryExcl()));
					m_addUpdateEventPart.setM_strProcGroup(Utility.convertNullToBlank(m_addUpdateEventPart.getM_strProcGroup()));
				}
				m_addUpdateEventPart.setM_boolViewAppCost(oldViewAppCostFlag);
				
				requestDVO.setM_abstractDVO(m_boolisAdd ? m_addUpdateEventPart : m_selectedPart);
				requestDVO.setM_userInfoDVO(getM_userInfoDVO());
				responseDVO = eventPartService.freezeCheck(requestDVO);
				if(null != responseDVO && null != responseDVO.getM_abstractDVO()){
					hmapDVO = (HashMapDVO) responseDVO.getM_abstractDVO();
					if(null != hmapDVO && null != hmapDVO.getM_hmpMap())
						checkFlagMap = hmapDVO.getM_hmpMap();
				}
				if(null != checkFlagMap && !checkFlagMap.isEmpty()){
					entireEventFlag = checkFlagMap.get(ApplicationConstantsIF.HMAP_KEY.ENTIRE_EVENT_FLAG);
					allAppFlag = checkFlagMap.get(ApplicationConstantsIF.HMAP_KEY.ALL_APP_FLAG);
					baseCostFlag = checkFlagMap.get(ApplicationConstantsIF.HMAP_KEY.BASE_COST_FLAG);
				}
				m_boolIsPartAppEditable = true;
				m_boolIsEventPartEditable = true;
				m_boolIsPartCostEditable = true;
				if(null != entireEventFlag && entireEventFlag){
					m_boolIsPartAppEditable = false; 
					m_boolIsEventPartEditable = false;
				} else if(null != allAppFlag && allAppFlag){
					m_boolIsPartAppEditable = false; 
				} else {
					m_boolIsPartAppEditable = true;
					m_boolIsEventPartEditable = true;
				}
				if(!m_boolSecurityCheck){
					m_boolIsPartAppEditable = false;
					m_boolIsEventPartEditable = false;
				}
				if((null != entireEventFlag && entireEventFlag) || (null != baseCostFlag && baseCostFlag)){
					if(ApplicationConstantsIF.APP_CONSTANTS.NEW_MODEL_EVENT_TYPE.equalsIgnoreCase(m_addUpdateEventPart.getM_strEventType())){
						m_boolIsPartAppEditable = false; //Possibly error in existing app
					} else if(ApplicationConstantsIF.APP_CONSTANTS.MASS_PRODUCTION_EVENT_TYPE.equalsIgnoreCase(m_addUpdateEventPart.getM_strEventType())){
						m_boolIsPartCostEditable = false; 
					} else if(ApplicationConstantsIF.APP_CONSTANTS.BUDGET_EVENT_TYPE.equalsIgnoreCase(m_addUpdateEventPart.getM_strEventType())){
						m_boolIsPartCostEditable = false; 
					} 
				}
				m_boolIsChanged = false;
				m_boolIsCostChanged = false;
				m_oldEventPart = setFromToPart(m_addUpdateEventPart , m_oldEventPart); //DONOT understand what it is for TODO: change to old = new
				
				resetDataGrid("maintainEventPartForm:eventDetailTabView:applicationDatatable");
				resetDataGrid("maintainEventPartForm:eventDetailTabView:partCostDatatable");
				
				if(null != m_addUpdateEventPart && null != m_addUpdateEventPart.getM_arlEventApps() && !m_addUpdateEventPart.getM_arlEventApps().isEmpty()){
					m_selectedApp = m_addUpdateEventPart.getM_arlEventApps().get(0);
				}
				if(null != m_addUpdateEventPart && null != m_addUpdateEventPart.getM_arlEventPartCosts() && !m_addUpdateEventPart.getM_arlEventPartCosts().isEmpty()){
					m_selectedCost = m_addUpdateEventPart.getM_arlEventPartCosts().get(0);
				}
				if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"searchEventParts.xhtml")
						|| FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"maintaineventapplication.xhtml")
						|| FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"maintainEventPartCostWrapper.xhtml")){
					if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"searchEventParts.xhtml"))
						tabActiveIndex = 0;
					FacesContext.getCurrentInstance().getExternalContext().redirect("maintainEventPart.xhtml");
				} 
				m_boolIsChanged = false;
				m_boolIsCostChanged = false;
	    	}
		} catch (ApplicationException e) {
			handleApplicationException(e,"searchEventPartForm:messages");
		} catch (Exception e) {
			handleSystemException(e, "searchEventPartForm:messages");
		} 
		
		if(isFocusValid){
			setFieldFocus("maintainEventPartForm:formFocusID","maintainEventPartForm:partNum");
		} else{
			isFocusValid = true;
		}
		
		logger.debug("\n Exiting fetchEventPartDetails() ");
	}
 
	private EventPartDVO setFromToPart(EventPartDVO fromEventPart, EventPartDVO toEventPart) {
		logger.debug("\n Entering setFromToPart() ");
		if(null != fromEventPart){
			toEventPart = new EventPartDVO();
			toEventPart.setM_arlEventApps(fromEventPart.getM_arlEventApps());
			toEventPart.setM_arlEventPartCosts(fromEventPart.getM_arlEventPartCosts());
			toEventPart.setM_strAmortVolume(fromEventPart.getM_strAmortVolume());
			toEventPart.setM_intInvestCostCode(fromEventPart.getM_intInvestCostCode());
			toEventPart.setM_intPartAddCode(fromEventPart.getM_intPartAddCode());
			toEventPart.setM_intRevNum(fromEventPart.getM_intRevNum());
			toEventPart.setM_strCarryExcl(fromEventPart.getM_strCarryExcl());
			toEventPart.setM_strDCLevel(fromEventPart.getM_strDCLevel());
			toEventPart.setM_strEventDesc(fromEventPart.getM_strEventDesc());
			toEventPart.setM_strEventName(fromEventPart.getM_strEventName());
			toEventPart.setM_strEventType(fromEventPart.getM_strEventType());
			toEventPart.setM_strPartColor(Utility.convertNullToBlank(fromEventPart.getM_strPartColor()));
			toEventPart.setM_strPartName(fromEventPart.getM_strPartName());
			toEventPart.setM_strPartNumber(fromEventPart.getM_strPartNumber());
			toEventPart.setM_strPartSectCode(fromEventPart.getM_strPartSectCode());
			toEventPart.setM_strPlantCode(fromEventPart.getM_strPlantCode());
			toEventPart.setM_strPmtCurr(fromEventPart.getM_strPmtCurr());
			toEventPart.setM_strProcGroup(fromEventPart.getM_strProcGroup());
			toEventPart.setM_strRptCurr(fromEventPart.getM_strRptCurr());
			toEventPart.setM_strSupplierName(fromEventPart.getM_strSupplierName());
			toEventPart.setM_strSupplierNo(fromEventPart.getM_strSupplierNo());
			toEventPart.setM_boolViewAppCost(fromEventPart.isM_boolViewAppCost());
		}
		logger.debug("\n Exiting setFromToPart() ");
		return toEventPart;
	}

	private boolean validateSelectedEventPart(EventPartDVO eventPartDVO) {
		logger.debug("\n Entering validateSelectedEventPart() ");
		boolean isvalid = false;
		if(m_boolisAdd && (null == eventPartDVO || null == eventPartDVO.getM_strEventName() || eventPartDVO.getM_strEventName().trim().isEmpty())){
			addMessage(FacesMessage.SEVERITY_WARN, "You must select an Event Name and Revision Number in order to add a new part." , null, null);
		} else if(!m_boolisAdd && (null == eventPartDVO || null == eventPartDVO.getM_strEventName() || eventPartDVO.getM_strEventName().trim().isEmpty())){
			addMessage(FacesMessage.SEVERITY_WARN, "Please select a record" , null, null);
		} else
			isvalid = true;
		logger.debug("\n Exiting validateSelectedEventPart() ");
		return isvalid;
	}
	
	public void lookupParts(ActionEvent actionEvent){
		logger.debug("\n Entering lookupParts() ");
		m_selectedPartLookupDVO = new PartLookupDVO();
		m_partLookupSearchDVO = new PartLookupDVO();
		m_partLookupSearchDVO.setM_strBaseTable(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PARTS_P_LOOKUP_BASE_TABLE);
		if(null != m_strEventParamName && !m_strEventParamName.trim().isEmpty()){
			m_partLookupSearchDVO.setM_strEventName(m_strEventParamName);
			m_partLookupSearchDVO.setM_strRevNo(String.valueOf(m_intEventRevision));
			m_partLookupSearchDVO.setM_intRevNo(m_intEventRevision);
		}
		m_partLookupList = new ArrayList<PartLookupDVO>();
		if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(
				ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"maintainEventPart.xhtml")){
			if(null != m_addUpdateEventPart.getM_strPartNumber() && !m_addUpdateEventPart.getM_strPartNumber().isEmpty()){
				m_partLookupSearchDVO.setM_strPartNo(m_addUpdateEventPart.getM_strPartNumber().trim());
			}
			findParts("MAINTAIN");
		} else if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(
				ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"copyEventPart.xhtml")){
			if(null != m_copyToPart.getM_strPartNumber() && !m_copyToPart.getM_strPartNumber().isEmpty()){
				m_partLookupSearchDVO.setM_strPartNo(m_copyToPart.getM_strPartNumber().trim());
			}
			findParts("COPY");
		} else {
			if(null != m_strPartNo && !m_strPartNo.isEmpty()){
				m_partLookupSearchDVO.setM_strPartNo(m_strPartNo.trim());
			}
			findParts("SEARCH");
		}
		logger.debug("\n Exiting lookupParts() ");
	}
	
	public void findParts(String type){
		logger.debug("\n Entering findParts() ");
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		m_partLookupSearchDVO.setM_strType(type);
		requestDVO.setM_abstractDVO(m_partLookupSearchDVO);
		requestDVO.setM_userInfoDVO(getM_userInfoDVO());
	    try {
	    	if(validatePartLookupSearch(m_partLookupSearchDVO)){
	    		m_partLookupSearchDVO.setM_intRevNo(
	    				(null != m_partLookupSearchDVO.getM_strRevNo() && !m_partLookupSearchDVO.getM_strRevNo().trim().isEmpty()) ?
	    						Integer.valueOf(m_partLookupSearchDVO.getM_strRevNo()) : 0);
	    		responseDVO = eventPartService.findParts(requestDVO);
	    		ListDVO listDVO = (ListDVO) responseDVO.getM_abstractDVO();
	    		m_partLookupList = (List<PartLookupDVO>) listDVO.getList();
	    		if(null != m_partLookupList && !m_partLookupList.isEmpty()){
	    			m_selectedPartLookupDVO = m_partLookupList.get(0);
	    		}
	    		resetDataGrid("partLookupDialogForm:partLookupTable");
	    	}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		} 
		logger.debug("\n Exiting findParts() ");
	}
	
	private boolean validatePartLookupSearch(PartLookupDVO lookupSearchDVO) {
		logger.debug("\n Entering validatePartLookupSearch() ");
		boolean isValid = false;
		if(null != lookupSearchDVO.getM_strType() && !"SEARCH".equalsIgnoreCase(lookupSearchDVO.getM_strType())){
			isValid = true;
		} else if(null != lookupSearchDVO &&  null != lookupSearchDVO.getM_strEventName() && ! lookupSearchDVO.getM_strEventName().trim().isEmpty()
				&& null != lookupSearchDVO.getM_strBaseTable() && !lookupSearchDVO.getM_strBaseTable().trim().isEmpty()){
			isValid = true;
		} else {
			addMessage(FacesMessage.SEVERITY_WARN , "Developer - You must set the BaseTable property and Event Name must have a value." , null , null);
		}
		logger.debug("\n Exiting validatePartLookupSearch() ");
		return isValid;
	}
	
	public void clearPartLookup(){
		logger.debug("\n Entering clearPartLookup() ");
		if(null != m_partLookupSearchDVO){
			m_partLookupSearchDVO.setM_strPartName("");
			m_partLookupSearchDVO.setM_strPartNo("");
		}
		m_partLookupList = new ArrayList<PartLookupDVO>();
		m_selectedPartLookupDVO = new PartLookupDVO();
		logger.debug("\n Exiting clearPartLookup() ");
	}
	
	public void selectPartFromLookup(){
		logger.debug("\n Entering selectPartFromLookup() ");
		String viewId = FacesContext.getCurrentInstance().getViewRoot().getViewId();
		if(null != m_selectedPartLookupDVO){
			if(viewId.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"searchEventParts.xhtml"))
				m_strPartNo =  m_selectedPartLookupDVO.getM_strPartNo();
			else if(viewId.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"maintainEventPart.xhtml")){
				m_addUpdateEventPart.setM_strPartNumber(m_selectedPartLookupDVO.getM_strPartNo());
				m_addUpdateEventPart.setM_strPartName(m_selectedPartLookupDVO.getM_strPartName());
			} else if(viewId.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"copyEventPart.xhtml")) {
				m_copyToPart.setM_strPartNumber(m_selectedPartLookupDVO.getM_strPartNo());
				m_copyToPart.setM_strPartName(m_selectedPartLookupDVO.getM_strPartName());
			}
		}
		logger.debug("\n Exiting selectPartFromLookup() ");
	}
	
	public void lookupSuppliers(ActionEvent actionEvent){
		logger.debug("\n Entering lookupSuppliers() ");
		m_supplierLookupSearchDVO = new SupplierLookupDVO();
		m_supplierLookupSearchDVO.setM_strBaseTable(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PARTS_P_LOOKUP_BASE_TABLE);
		if(null != m_strEventParamName && !m_strEventParamName.trim().isEmpty()){
			m_supplierLookupSearchDVO.setM_strEventName(m_strEventParamName);
			m_supplierLookupSearchDVO.setM_strRevNo(String.valueOf(m_intEventRevision));
			m_supplierLookupSearchDVO.setM_intRevNo(m_intEventRevision);
		}
		m_supplierLookupList = new ArrayList<SupplierLookupDVO>();
		if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(
				ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"maintainEventPart.xhtml")){
			if(null != m_addUpdateEventPart.getM_strSupplierNo() && !m_addUpdateEventPart.getM_strSupplierNo().isEmpty()){
				m_supplierLookupSearchDVO.setM_strSupplierNo(m_addUpdateEventPart.getM_strSupplierNo().trim());
			}
			findSuppliers("MAINTAIN");
		} else if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(
				ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"copyEventPart.xhtml")){
			if(null != m_copyToPart.getM_strSupplierNo() && !m_copyToPart.getM_strSupplierNo().isEmpty()){
				m_supplierLookupSearchDVO.setM_strSupplierNo(m_copyToPart.getM_strSupplierNo().trim());
			}
			findSuppliers("COPY");
		} else {
			if(null != m_strSupplierNumber && !m_strSupplierNumber.isEmpty()){
				m_supplierLookupSearchDVO.setM_strSupplierNo(m_strSupplierNumber.trim());
			}
			findSuppliers("SEARCH");
		}
		logger.debug("\n Exiting lookupSuppliers() ");
	}
	
	public void findSuppliers(String type){
		logger.debug("\n Entering findSuppliers() ");
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		m_supplierLookupSearchDVO.setM_strType(type);
		requestDVO.setM_abstractDVO(m_supplierLookupSearchDVO);
		requestDVO.setM_userInfoDVO(getM_userInfoDVO());
	    try {
	    	if(validateSupplierLookupSearch(m_supplierLookupSearchDVO)){
	    		m_supplierLookupSearchDVO.setM_intRevNo(
	    				(null != m_supplierLookupSearchDVO.getM_strRevNo() && !m_supplierLookupSearchDVO.getM_strRevNo().trim().isEmpty()) 
	    				? Integer.valueOf(m_supplierLookupSearchDVO.getM_strRevNo()) : 0);
	    		responseDVO = eventPartService.findSuppliers(requestDVO);
	    		ListDVO listDVO = (ListDVO) responseDVO.getM_abstractDVO();
	    		m_supplierLookupList = (List<SupplierLookupDVO>) listDVO.getList();
	    		if(null != m_supplierLookupList && !m_supplierLookupList.isEmpty()){
	    			m_selectedSupplierLookupDVO = m_supplierLookupList.get(0);
	    		}
	    		resetDataGrid("suppLookupDialogForm:suppLookupTable");
	    	}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}  
		logger.debug("\n Exiting findSuppliers() ");
	}
	
	private boolean validateSupplierLookupSearch(SupplierLookupDVO lookupSearchDVO) {
		logger.debug("\n Entering validateSupplierLookupSearch() ");
		boolean isValid = false;
		if(null != lookupSearchDVO.getM_strType() && !"SEARCH".equalsIgnoreCase(lookupSearchDVO.getM_strType())){
			isValid = true;
		} else if(null != lookupSearchDVO &&  null != lookupSearchDVO.getM_strEventName() && ! lookupSearchDVO.getM_strEventName().trim().isEmpty()
				&& null != lookupSearchDVO.getM_strBaseTable() && !lookupSearchDVO.getM_strBaseTable().trim().isEmpty()){
			isValid = true;
		} else {
			addMessage(FacesMessage.SEVERITY_WARN , "Developer - You must set the BaseTable property and Event Name must have a value." , null , null);
		}
		logger.debug("\n Exiting validateSupplierLookupSearch() ");
		return isValid;
	}
	
	public void clearSupplierLookup(){
		logger.debug("\n Entering clearSupplierLookup() ");
		if(null != m_supplierLookupSearchDVO){
			m_supplierLookupSearchDVO.setM_strSupplierName("");
			m_supplierLookupSearchDVO.setM_strSupplierNo("");
		}
		m_supplierLookupList = new ArrayList<SupplierLookupDVO>();
		m_selectedSupplierLookupDVO = new SupplierLookupDVO();
		logger.debug("\n Exiting clearSupplierLookup() ");
	}
	
	public void selectSupplierFromLookup(){
		logger.debug("\n Entering selectSupplierFromLookup() ");
		String viewId = FacesContext.getCurrentInstance().getViewRoot().getViewId();
		if(null != m_selectedSupplierLookupDVO){
			if(viewId.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"searchEventParts.xhtml")){
				m_strSupplierNumber =  m_selectedSupplierLookupDVO.getM_strSupplierNo();
				m_strSupplierName =  m_selectedSupplierLookupDVO.getM_strSupplierName();
			} else if(viewId.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"maintainEventPart.xhtml")){
				m_addUpdateEventPart.setM_strSupplierNo(m_selectedSupplierLookupDVO.getM_strSupplierNo());
				m_addUpdateEventPart.setM_strSupplierName(m_selectedSupplierLookupDVO.getM_strSupplierName());
			} else if(viewId.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"copyEventPart.xhtml")) {
				m_copyToPart.setM_strSupplierNo(m_selectedSupplierLookupDVO.getM_strSupplierNo());
				m_copyToPart.setM_strSupplierName(m_selectedSupplierLookupDVO.getM_strSupplierName());
			}
		}
		logger.debug("\n Exiting selectSupplierFromLookup() ");
	}

	public void onTabChange(TabChangeEvent event) {
		logger.debug("\n Entering onTabChange() ");
        String tabTitle = event.getTab().getTitle();
        if("Applications".equalsIgnoreCase(tabTitle)){
        	tabActiveIndex = 0;
        } else if("Cost".equalsIgnoreCase(tabTitle)) {
        	tabActiveIndex = 1;
        } else 
        	tabActiveIndex = 0;
        logger.debug("\n Exiting onTabChange() ");
	}
	
	public void onPartNoChange(){
		logger.debug("\n Entering onPartNoChange() ");
		String partName = null;
		if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(
					ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"maintainEventPart.xhtml")){
			if(null == m_addUpdateEventPart.getM_strPartNumber() || m_addUpdateEventPart.getM_strPartNumber().trim().isEmpty()){
				m_addUpdateEventPart.setM_strPartName("");
			} else {
				try{
					partName = eventPartService.getPart(m_addUpdateEventPart.getM_strPartNumber().trim());
					if(null == partName){
						partName = eventPartService.getEventNewPart(m_addUpdateEventPart.getM_strPartNumber().trim());
					}
					m_addUpdateEventPart.setM_strPartName(Utility.convertNullToBlank(partName));
				} catch(ApplicationException e){
					handleApplicationException(e);
				}
			} 
		} else if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(
					ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"copyEventPart.xhtml")){
			if(null == m_copyToPart.getM_strPartNumber() || m_copyToPart.getM_strPartNumber().trim().isEmpty()){
				m_copyToPart.setM_strPartName("");
			} else {
				try{
					partName = eventPartService.getPart(m_copyToPart.getM_strPartNumber().trim());
					if(null == partName || partName.trim().isEmpty()){
						partName = eventPartService.getEventNewPart(m_copyToPart.getM_strPartNumber().trim());
					}
					m_copyToPart.setM_strPartName(partName);
				} catch(ApplicationException e){
					handleApplicationException(e);
				}
			}
		}
		logger.debug("\n Exiting onPartNoChange() ");
	}
	
	public void onSupplierNoChange(){
		logger.debug("\n Entering onSupplierNoChange() ");
		try {
			if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(
					ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"searchEventParts.xhtml")){
				if(null == m_strSupplierNumber || m_strSupplierNumber.trim().isEmpty()){
					m_strSupplierName = "";
				} else {
					m_strSupplierName = eventPartService.getSupplier(m_strSupplierNumber.trim());
				}
			} else if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(
						ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"maintainEventPart.xhtml")){
				if(null == m_addUpdateEventPart.getM_strSupplierNo() || m_addUpdateEventPart.getM_strSupplierNo().trim().isEmpty()){
					m_addUpdateEventPart.setM_strSupplierName("");
				} else {
						m_addUpdateEventPart.setM_strSupplierName(eventPartService.getSupplier(m_addUpdateEventPart.getM_strSupplierNo().trim()));
				}
			} else if(FacesContext.getCurrentInstance().getViewRoot().getViewId().equalsIgnoreCase(
						ApplicationConstantsIF.APP_CONSTANTS.XHTML_FILES_PATH+"copyEventPart.xhtml")){
				if(null == m_copyToPart.getM_strSupplierNo() || m_copyToPart.getM_strSupplierNo().trim().isEmpty()){
					m_copyToPart.setM_strSupplierName("");
				} else {
					m_copyToPart.setM_strSupplierName(eventPartService.getSupplier( m_copyToPart.getM_strSupplierNo().trim()));
				}
			}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}
		logger.debug("\n Exiting onSupplierNoChange() ");
	}
	
	public void updateEventApplication(String applyToBudgetEvent){
		logger.debug("\n Entering updateEventApplication() ");
		RequestDVO requestDVO = instantiateRequestDVO();
		ResponseDVO responseDVO = null;
		AbstractDVO absDVO = new AbstractDVO();
		StringBuffer errorRecords = new StringBuffer(); 
		ListDVO listDVO = new ListDVO();
		HashMap<String , Object> finalMap = new HashMap<String, Object>();
		HashMapDVO hMapDVO = new HashMapDVO();
		ArrayList<EventApplicationDVO> budgetEventPartsList=new ArrayList<EventApplicationDVO>();
		
		
		if(priorBudgetEventAndRev!=null&&priorBudgetEventAndRev[0]!=null&&!priorBudgetEventAndRev[0].isEmpty()){
			if(applyToBudgetEvent.equalsIgnoreCase("TRUE")){
				EventApplicationDVO eventAppDVO=null;
				for( EventApplicationDVO budgetEventPart:m_addUpdateEventPart.getM_arlEventApps())
				{	
					eventAppDVO=new EventApplicationDVO(budgetEventPart);
					eventAppDVO.setM_strEventName(priorBudgetEventAndRev[0]);
					eventAppDVO.setM_intRevNo(Integer.parseInt(priorBudgetEventAndRev[1]));
					budgetEventPartsList.add(eventAppDVO);
				}
			}
		}
		
		finalMap.put("MAIN_EVENT_LIST", m_addUpdateEventPart.getM_arlEventApps());
		finalMap.put("ATTACHED_EVENT_LIST", budgetEventPartsList);
		hMapDVO.setM_hmpMap(finalMap);
		absDVO.setObject(hMapDVO);
		requestDVO.setM_abstractDVO(absDVO);
		requestDVO.setM_userInfoDVO(getM_userInfoDVO());
	    try {
	    	if(validateAppList(m_addUpdateEventPart.getM_arlEventApps())){
		    	responseDVO = eventPartService.updateEventApplication(requestDVO);
		    	absDVO = responseDVO.getM_abstractDVO();
		    	errorRecords = (StringBuffer) absDVO.getObject();
	    		if(0 == errorRecords.length()){
	    			addMessage(FacesMessage.SEVERITY_INFO, "Updated successfully" , null, null);
	    		} else {
	    			addMessage(FacesMessage.SEVERITY_ERROR, "Unable to update the records" , null, null);
	    			addMessage(FacesMessage.SEVERITY_ERROR, "Unable to save record :"+errorRecords , null, null);
	    		}
	    		fetchEventPartDetails(m_boolisAdd);
	    	}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}
		logger.debug("\n Exiting updateEventApplication() ");
	}
	
	private boolean validateAppList(List<EventApplicationDVO> appList){
		logger.debug("\n Entering validateAppList() ");
		boolean isValid = true;
		int i = 0;
		String regex = "^\\-?[0-9]\\d*(\\.\\d+)?$";
		String qtyLimitRegex = "^\\-?\\d{1,9}(\\.\\d+)?$";
		String rateLimitRegex = "^\\-?\\d{1,3}(\\.\\d{1,4})?$";
		if(null != appList && !appList.isEmpty()){
			for(EventApplicationDVO eventApp : appList){
				i++;
				if(null == eventApp.getM_strQty() || eventApp.getM_strQty().trim().isEmpty()){
					addMessage(FacesMessage.SEVERITY_WARN, "Quantity is required for row :"+i, null, null);
					isValid = false;
					break;
				} else if(null != eventApp.getM_strQty() && !eventApp.getM_strQty().trim().matches(regex)) {
					addMessage(FacesMessage.SEVERITY_WARN, "Quantity is invalid for row :"+i, null, null);
					isValid = false;
					break;
				} else if(null != eventApp.getM_strQty() && !eventApp.getM_strQty().trim().matches(qtyLimitRegex)) {
					addMessage(FacesMessage.SEVERITY_WARN, "Quantity should be between 999999999 to -999999999 for row :"+i, null, null);
					isValid = false;
					break;
				}
				
				if(null == eventApp.getM_strShareRate() || eventApp.getM_strShareRate().trim().isEmpty()){
					addMessage(FacesMessage.SEVERITY_WARN, "Share Rate is required for row :"+i, null, null);
					isValid = false;
					break;
				} else if(null != eventApp.getM_strShareRate() && !eventApp.getM_strShareRate().trim().matches(regex)) {
					addMessage(FacesMessage.SEVERITY_WARN, "Share Rate is invalid for row :"+i, null, null);
					isValid = false;
					break;
				} else if(null != eventApp.getM_strShareRate() && !eventApp.getM_strShareRate().trim().matches(rateLimitRegex)) {
					addMessage(FacesMessage.SEVERITY_WARN, "Share Rate should be between 999.9999 to -999.9999 for row :"+i, null, null);
					isValid = false;
					break;
				}
			}
		}
		logger.debug("\n Exiting validateAppList() ");
		return isValid;
	}
	
	public void updatePartCostList(){
		logger.debug("\n Entering updatePartCostList() ");
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		AbstractDVO absDVO = new AbstractDVO();
		StringBuffer errorRecords = new StringBuffer(); 
		ListDVO listDVO = new ListDVO();
		listDVO.setList(m_addUpdateEventPart.getM_arlEventPartCosts());
		requestDVO.setM_abstractDVO(listDVO);
		requestDVO.setM_userInfoDVO(getM_userInfoDVO());
	    try {
	    	if(validatePartCostList(m_addUpdateEventPart.getM_arlEventPartCosts())){
		    	responseDVO = eventPartService.updatePartCostList(requestDVO);
		    	absDVO = responseDVO.getM_abstractDVO();
		    	errorRecords = (StringBuffer) absDVO.getObject();
	    		if(0 == errorRecords.length()){
	    			addMessage(FacesMessage.SEVERITY_INFO, "Updated successfully" , null, null);
	    		} else {
	    			addMessage(FacesMessage.SEVERITY_ERROR, "Unable to update the records" , null, null);
	    			addMessage(FacesMessage.SEVERITY_ERROR, "Unable to save record :"+errorRecords , null, null);
	    		}
	    		fetchEventPartDetails(m_boolisAdd);
	    	}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}
		logger.debug("\n Exiting updatePartCostList() ");
	}
	
	private boolean validatePartCostList(List<EventPartCostDVO> costList){
		logger.debug("\n Entering validatePartCostList() ");
		boolean isValid = true;
		int i = 0;
		String regex = "^\\-?[0-9]\\d*(\\.\\d+)?$";
		if(null != costList && !costList.isEmpty()){
			for(EventPartCostDVO costDVO : costList){
				i++;
				if(null == costDVO.getM_strBaseCost() || costDVO.getM_strBaseCost().trim().isEmpty()){
					addMessage(FacesMessage.SEVERITY_WARN, "Base Cost is required for row :"+i, null, null);
					isValid = false;
					break;
				} else if(null != costDVO.getM_strBaseCost() && !costDVO.getM_strBaseCost().trim().matches(regex)) {
					addMessage(FacesMessage.SEVERITY_WARN, "Base Cost is invalid for row :"+i, null, null);
					isValid = false;
					break;
				}
			}
		}
		logger.debug("\n Exiting validatePartCostList() ");
		return isValid;
	}
	
	public String cancel(String returnPage , String currentPage){
		logger.debug("\n Entering cancel() ");
		m_displayMessage = null;
		if("searchEventParts".equalsIgnoreCase(returnPage)){
			findEventPartList(false);
			m_addUpdateEventPart = null;
			if(null != currentPage && currentPage.equalsIgnoreCase("COPY_EVENT_PART")){
				m_selectedPart = setFromToPart(m_copyFromPart, m_selectedPart);
			}
			setFieldFocus("searchEventPartForm:formFocusID","searchEventPartForm:eventName");
		} 
		logger.debug("\n Exiting cancel() ");
		return returnPage+"?faces-redirect=true";
	}
	
	public void rowSelectCopyEventPart(){
		isFocusValid = false;
		openCopyEventPart(false);
	}
	
	public String openCopyEventPart(Boolean doRedirect){
		logger.debug("\n Entering openCopyEventPart() ");
		String returnPage = null;
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		AbstractDVO abstractDVO = new AbstractDVO();
	    List<DropdownDVO> inList = new ArrayList<DropdownDVO>();
		HashMapDVO hmapDVO = new HashMapDVO();
		HashMap hmap = new  HashMap();
		List<EventApplicationDVO> fromAppList = new ArrayList<EventApplicationDVO>();
		List<EventPartCostDVO> fromCostList = new ArrayList<EventPartCostDVO>();
		List<EventApplicationDVO> toAppList = new ArrayList<EventApplicationDVO>();
		List<EventPartCostDVO> toCostList = new ArrayList<EventPartCostDVO>();
		
		try {
			if(null != m_selectedPart && null != m_selectedPart.getM_strEventName() && null != m_selectedPart.getM_strPartNumber()){
				m_copyToPart = new EventPartDVO();
				m_copyToPart.setM_arlEventApps(new ArrayList<EventApplicationDVO>());
				m_copyToPart.setM_arlEventPartCosts(new ArrayList<EventPartCostDVO>());
				
				DropdownDVO obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.PART_COLOR_DROPDOWN,
	    				  EventProcessingSQLIF.PART_COLOR_DETAILS,
	    				  ApplicationConstantsIF.APP_CONSTANTS.PART_COLOR_CODE_COLUMN,
	    				  ApplicationConstantsIF.APP_CONSTANTS.PART_COLOR_CODE_COLUMN, null, false);
	    		inList.add(obj);
	    		obj = new DropdownDVO(ApplicationConstantsIF.APP_CONSTANTS.CURRENCY_DROPDOWN,
	    				  EventProcessingSQLIF.COPY_PAYMENT_CURR_DD,
	    				  ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN,
	    				  ApplicationConstantsIF.APP_CONSTANTS.DISPLAY_CODE_COLUMN ,null);
	    		inList.add(obj);
	    		
				abstractDVO.setObject(inList);
	    		requestDVO.setM_abstractDVO(abstractDVO);
	    		requestDVO.setM_userInfoDVO(getM_userInfoDVO());
	    		responseDVO = eventPartService.populateDropdown(requestDVO);
	    		LinkedHashMap<String,LinkedHashMap<Object,Object>> outMap = (LinkedHashMap<String,LinkedHashMap<Object,Object>>)responseDVO.getM_abstractDVO().getObject();
	    		m_hmpPartColor = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.PART_COLOR_DROPDOWN);
	    		m_hmpCopyPaymentCurr = outMap.get(ApplicationConstantsIF.APP_CONSTANTS.CURRENCY_DROPDOWN);
	    		
				requestDVO.setM_abstractDVO(m_selectedPart);
				requestDVO.setM_userInfoDVO(getM_userInfoDVO());
				responseDVO = eventPartService.getSelectedPartDetails(requestDVO);
				
				if(null != responseDVO){
					hmapDVO = (HashMapDVO) responseDVO.getM_abstractDVO();
					hmap = hmapDVO.getM_hmpMap();
					m_copyFromPart = (EventPartDVO) hmap.get(ApplicationConstantsIF.HMAP_KEY.COPY_EVENT_PART);
					m_copyFromPart.setM_strAmortVolume(null == m_copyFromPart.getM_strAmortVolume() || m_copyFromPart.getM_strAmortVolume().isEmpty() 
							? "0" : m_copyFromPart.getM_strAmortVolume());
					m_copyToPart = setFromToPart(m_copyFromPart, m_copyToPart);
					m_eventAppFromList = (List<EventApplicationDVO>) hmap.get(ApplicationConstantsIF.HMAP_KEY.FROM_APP_LIST);
					m_eventAppToList = (List<EventApplicationDVO>) hmap.get(ApplicationConstantsIF.HMAP_KEY.TO_APP_LIST);
					m_eventPartCostFromList = (List<EventPartCostDVO>) hmap.get(ApplicationConstantsIF.HMAP_KEY.FROM_COST_LIST);
					m_eventPartCostToList = (List<EventPartCostDVO>) hmap.get(ApplicationConstantsIF.HMAP_KEY.TO_COST_LIST);
					if(null != m_eventAppFromList && !m_eventAppFromList.isEmpty()){
						m_selectedAppFrom = m_eventAppFromList.get(0);
					} else {
						m_selectedAppFrom = null;
					}
					if(null != m_eventAppToList && !m_eventAppToList.isEmpty()){
						m_selectedAppTo = m_eventAppToList.get(0);
					} else {
						m_selectedAppTo = null;
					}
					if(null != m_eventPartCostFromList && !m_eventPartCostFromList.isEmpty()){
						m_selectedPartCostFrom = m_eventPartCostFromList.get(0);
					} else {
						m_selectedPartCostFrom = null;
					}
					if(null != m_eventPartCostToList && !m_eventPartCostToList.isEmpty()){
						m_selectedPartCostTo = m_eventPartCostToList.get(0);
					} else {
						m_selectedPartCostTo = null;
					}
				}
				returnPage = doRedirect ? "copyEventPart?faces-redirect=true" : null;
				if(doRedirect){
					m_intCopyTabIndex = 0;
				}
			} else {
				addMessage(FacesMessage.SEVERITY_WARN, "Please select a record to copy", null, null);
			}
			if(isFocusValid){
				setFieldFocus("maintainEventPartForm:formFocusID","maintainEventPartForm:eventDetailTabView:partNumTo");
			} else{
				isFocusValid = true;
			}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		} 
		if(!doRedirect)
			RequestContext.getCurrentInstance().update("@form");
		logger.debug("\n Exiting openCopyEventPart() ");
		return returnPage;
	}
	
	public String copyEventPart(String actionType){
		logger.debug("\n Entering copyEventPart() ");
		RequestDVO requestDVO = new RequestDVO();
		ResponseDVO responseDVO = null;
		HashMapDVO hmapDVO = new HashMapDVO();
		HashMap hmap = new  HashMap();
		boolean isSuccess = false;
		String returnPage = null , returnMessage = null;
		try {
				if(null != m_copyToPart.getM_strCarryExcl() && m_copyToPart.getM_strCarryExcl().equalsIgnoreCase("E"))
					m_copyToPart.setM_intInvestCostCode(1);
				else
					m_copyToPart.setM_intInvestCostCode(0);
				hmap.put(ApplicationConstantsIF.HMAP_KEY.OLD_EVENT_PART_DVO, m_copyFromPart);
				hmap.put(ApplicationConstantsIF.HMAP_KEY.NEW_EVENT_PART_DVO, m_copyToPart);
				hmap.put(ApplicationConstantsIF.HMAP_KEY.APPLICATION_COPY_LIST, m_eventAppToList);
				hmap.put(ApplicationConstantsIF.HMAP_KEY.PART_COST_COPY_LIST, m_eventPartCostToList);
				hmapDVO.setM_hmpMap(hmap);
				requestDVO.setM_abstractDVO(hmapDVO);
				requestDVO.setM_userInfoDVO(getM_userInfoDVO());
				responseDVO = eventPartService.copyEventPart(requestDVO);
				if(null != responseDVO){
    				hmapDVO = new HashMapDVO();
    				hmap = new HashMap();
    				hmapDVO = (HashMapDVO) responseDVO.getM_abstractDVO();
    				hmap = hmapDVO.getM_hmpMap();
    				isSuccess = ((Boolean)hmap.get(ApplicationConstantsIF.APP_CONSTANTS.IS_SUCCESS)).booleanValue();
    				returnMessage = (String) ((null != hmap.get(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE)) ?
    						hmap.get(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE) : "");
    			}
				if(isSuccess){
	    			m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_INFO, "Record added succesfully" , null);
	    			findEventPartList(false);
	    			if(null != actionType && actionType.equalsIgnoreCase("OK"))
	    				returnPage = "searchEventParts?faces-redirect=true";
	    		} else {
	    			m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, "Unable to add the record<br/>"+returnMessage , null);
	    		}
		} catch (ApplicationException e) {
			handleApplicationException(e);
		} 
		logger.debug("\n Exiting copyEventPart() ");
		return returnPage;
	}

	private boolean validateCopyPart() {
		logger.debug("\n Entering validateCopyPart() ");
		String regex = "^\\-?[0-9]\\d*(\\.\\d+)?$";
		if(null != m_copyFromPart && null != m_copyToPart){
			m_copyToPart.setM_strPartColor(null == m_copyToPart.getM_strPartColor() ? "" : m_copyToPart.getM_strPartColor());
			if(m_copyFromPart.getM_strPartNumber().equalsIgnoreCase(m_copyToPart.getM_strPartNumber())
					&& m_copyFromPart.getM_strPartColor().equalsIgnoreCase(m_copyToPart.getM_strPartColor())
					&& m_copyFromPart.getM_strSupplierNo().equalsIgnoreCase(m_copyToPart.getM_strSupplierNo())){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Part Number, Part Color Code, or Supplier Number must be different from the original Part to copy a Part" , null);
				return false;
			}
			if(null == m_copyToPart.getM_strPartNumber() || m_copyToPart.getM_strPartNumber().trim().isEmpty()){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "To Part Number is required" , null);
				return false;
			}
			if(!validatePart(m_copyToPart.getM_strPartNumber()) && !validateEventNewPart(m_copyToPart.getM_strPartNumber())){
				m_partLookupSearchDVO = new PartLookupDVO();
				m_selectedPartLookupDVO = new PartLookupDVO();
				m_partLookupSearchDVO.setM_strPartNo(m_copyToPart.getM_strPartNumber());
				RequestContext.getCurrentInstance().update("addPartDialog");
				RequestContext.getCurrentInstance().execute("PF('confirmDialogAddPart').show();");
				return false;
			}
			if(null != m_copyToPart.getM_strPartColor() && !m_copyToPart.getM_strPartColor().trim().isEmpty()
					&& !m_copyToPart.getM_strPartColor().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE)){
				if(!m_hmpPartColor.containsValue(m_copyToPart.getM_strPartColor())){
					m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Part Color Code is invalid" , null);
					return false;
				}
			} 
			if(null == m_copyToPart.getM_strSupplierNo() || m_copyToPart.getM_strSupplierNo().trim().isEmpty()){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Supplier Number is required" , null);
				return false;
			} else if(!validateSupplier(Utility.trimStringValue(Utility.convertNullToBlank(m_copyToPart.getM_strSupplierNo())))){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Supplier Number is invalid" , null);
				return false;
			}
			if(validateEventPartSupplier(m_copyToPart.getM_strEventName() , m_copyToPart.getM_intRevNum() , m_copyToPart.getM_strPartNumber()
					, m_copyToPart.getM_strPartColor() , m_copyToPart.getM_strSupplierNo())){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Destination Part/Supplier already exists on this event" , null);
				return false;
			}
			if(null != m_copyToPart.getM_strCarryExcl() && !m_copyToPart.getM_strCarryExcl().trim().isEmpty()
					&& !m_copyToPart.getM_strCarryExcl().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE)){
				if(!m_hmpCarryExclusive.containsValue(m_copyToPart.getM_strCarryExcl())){
					m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Carryover/Exclusive code is invalid" , null);
					return false;
				}
			} 
			if(null == m_copyToPart.getM_strProcGroup() || m_copyToPart.getM_strProcGroup().trim().isEmpty()
					|| m_copyToPart.getM_strProcGroup().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE)){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Procurement Group is required" , null);
				return false;
			} else if(null != m_copyToPart.getM_strProcGroup() && !m_copyToPart.getM_strProcGroup().trim().isEmpty()
					&& !m_copyToPart.getM_strProcGroup().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE)){
				if(!m_hmpProcGrp.containsValue(m_copyToPart.getM_strProcGroup())){
					m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Procurement Group is invalid" , null);
					return false;
				}
			}
			if(null == m_copyToPart.getM_strRptCurr() || m_copyToPart.getM_strRptCurr().trim().isEmpty()
					|| m_copyToPart.getM_strRptCurr().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE)){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Reporting Currency Code is required" , null);
				return false;
			} else if(null != m_copyToPart.getM_strRptCurr() && !m_copyToPart.getM_strRptCurr().trim().isEmpty()
					&& m_copyToPart.getM_strRptCurr().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE)){
				if(!m_hmpCopyPaymentCurr.containsValue(m_copyToPart.getM_strRptCurr())){
					m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Reporting Currency Code is invalid" , null);
					return false;
				}
			}
			if(null == m_copyToPart.getM_strPmtCurr() || m_copyToPart.getM_strPmtCurr().trim().isEmpty()
					|| m_copyToPart.getM_strPmtCurr().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE)){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Payment Currency Code is required" , null);
				return false;
			} else if(null != m_copyToPart.getM_strPmtCurr() && !m_copyToPart.getM_strPmtCurr().trim().isEmpty()
					&& m_copyToPart.getM_strPmtCurr().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE)){
				if(!m_hmpCopyPaymentCurr.containsValue(m_copyToPart.getM_strPmtCurr())){
					m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Payment Currency Code is invalid" , null);
					return false;
				}
			}
			if(null == m_copyToPart.getM_strAmortVolume() || m_copyToPart.getM_strAmortVolume().trim().isEmpty()){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Amortization Volume is required" , null);
				return false;
			} else if(null != m_copyToPart.getM_strAmortVolume() && !m_copyToPart.getM_strAmortVolume().trim().isEmpty()
					&& !m_copyToPart.getM_strAmortVolume().matches(regex)){
				m_displayMessage = new FacesMessage(FacesMessage.SEVERITY_WARN, "Amortization Volume is invalid" , null);
				return false;
			} 
		}
		logger.debug("\n Exiting validateCopyPart() ");
		return true;
	}

	private boolean validateEventPartSupplier(String eventName, int revNum,
			String partNumber, String partColor, String supplierNo) {
		logger.debug("\n Entering validateEventPartSupplier() ");
		boolean isValid = false;
	    try {
	    	isValid = eventPartService.validateEventPartSupplier(eventName , revNum , partNumber , partColor , supplierNo);
		} catch (ApplicationException e) {
			handleApplicationException(e);
		}
		logger.debug("\n Exiting validateEventPartSupplier() ");
		return isValid;
	}
	
	
	public void confirmAction(String actionType , String buttonName){
		logger.debug("\n Entering confirmAction() ");
		m_strActionType = actionType;
		m_strButtonName = buttonName;
		m_strConfirmationMsgUpd = null;
		m_strConfirmationMsgDel = null;
		m_strConfirmationMsgCpy = null;
		m_strConfirmationMsgAddAct = null;
		m_strConfirmationMsgUpdAct = null;
		m_strConfirmationMsgUpdApp = null;
		m_strConfirmationMsgUpdCst = null;
		if(null != m_strActionType && m_strActionType.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.UPDATE_EVENT_PART_LIST_ACTION)){
			m_strConfirmationMsgUpd = "Are you sure you want to update this record ?";
		} else if(null != m_strActionType && m_strActionType.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.DELETE_EVENT_PART_ACTION)){
			if(validateDeleteEventPart())
				m_strConfirmationMsgDel = "Are you sure you want to delete this record ?";
		} else if(null != m_strActionType && m_strActionType.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.COPY_EVENT_PART_ACTION)){
			if(validateCopyPart()){
				m_strConfirmationMsgCpy = "Are you sure you want to add this record ?";
			}
		} else if(null != m_strActionType && m_strActionType.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.ADD_UPDATE_EVENT_PART_ACTION)){
			if(validateEventPartAddUpdate()){
				if(m_boolisAdd)
					m_strConfirmationMsgAddAct = "Are you sure you want to add this record ?";
				else
					m_strConfirmationMsgUpdAct = "Are you sure you want to update this record ?";
			}
		}
		else if(null != m_strActionType && m_strActionType.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.UPDATE_PART_APP_LIST_ACTION)){
			m_strConfirmationMsgUpdApp = "Are you sure you want to update this record ?";
		} else if(null != m_strActionType && m_strActionType.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.UPDATE_PART_COST_LIST_ACTION)){
			m_strConfirmationMsgUpdCst = "Are you sure you want to update this record ?";
		} 
		if(null != m_strConfirmationMsgUpd && !m_strConfirmationMsgUpd.isEmpty()) {
			RequestContext.getCurrentInstance().update("confirmDialog");
			RequestContext.getCurrentInstance().execute("PF('confirmDialogApply').show();");
		}
		if(null != m_strConfirmationMsgDel && !m_strConfirmationMsgDel.isEmpty()) {
			RequestContext.getCurrentInstance().update("confirmDialog");
			RequestContext.getCurrentInstance().execute("PF('confirmDialogDelete').show();");
		}
		if(null != m_strConfirmationMsgCpy && !m_strConfirmationMsgCpy.isEmpty()) {
			RequestContext.getCurrentInstance().update("confirmDialog");
			RequestContext.getCurrentInstance().execute("PF('confirmDialogApplyOk').show();");
		}
		if(null != m_strConfirmationMsgAddAct && !m_strConfirmationMsgAddAct.isEmpty()) {
			RequestContext.getCurrentInstance().execute("PF('confirmDialogAddAct').show();");
		}
		if(null != m_strConfirmationMsgUpdAct && !m_strConfirmationMsgUpdAct.isEmpty()) {
			RequestContext.getCurrentInstance().execute("PF('confirmDialogUpdAct').show();");
		}
		logger.debug("\n Exiting confirmAction() ");
	}
	
	public String executeAction(){
		logger.debug("\n Entering executeAction() ");
		String returnPage = "";
		if(null != m_strActionType && m_strActionType.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.UPDATE_EVENT_PART_LIST_ACTION)){
			updateEventPartList();
		} else if(null != m_strActionType && m_strActionType.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.DELETE_EVENT_PART_ACTION)){
			returnPage = deleteEventPart(); 
		} else if(null != m_strActionType && m_strActionType.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.COPY_EVENT_PART_ACTION)){
			returnPage = copyEventPart(m_strButtonName); 
		} else if(null != m_strActionType && m_strActionType.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.ADD_UPDATE_EVENT_PART_ACTION)){
			returnPage = addUpdateEventPart(m_strButtonName);
		} else if(null != m_strActionType && m_strActionType.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.UPDATE_PART_APP_LIST_ACTION)){
			updateEventApplication("FALSE");
		} else if(null != m_strActionType && m_strActionType.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.UPDATE_PART_COST_LIST_ACTION)){
			updatePartCostList();
		}
		logger.debug("\n Exiting executeAction() ");
		return returnPage;
	}
	
	public void displayInvalidPartMessage(){
		addMessage(FacesMessage.SEVERITY_WARN, "Part Number is invalid", null, null);
	}
	
	public void sortListner(String currentScreen , String sortedList){
		logger.debug("\n Entering sortListner() ");
		if(null != sortedList){
			if(sortedList.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PART_LIST)){
				if(null != m_eventPartList && !m_eventPartList.isEmpty()){
					m_selectedPart = m_eventPartList.get(0);
				}
				if(null != currentScreen && currentScreen.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.MAINTAIN_EVENT_PART)){
					fetchEventPartDetails(m_boolisAdd);
					RequestContext.getCurrentInstance().update("@form");
				} else if(null != currentScreen && currentScreen.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.COPY_EVENT_PART)){
					openCopyEventPart(false);
				}
			} else if(sortedList.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PART_COST_LIST)){
				if(null != m_addUpdateEventPart.getM_arlEventPartCosts() && !m_addUpdateEventPart.getM_arlEventPartCosts().isEmpty()){
					m_selectedCost = m_addUpdateEventPart.getM_arlEventPartCosts().get(0);
				}
			} else if(sortedList.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PART_APPLICATION_LIST)){
				if(null != m_addUpdateEventPart.getM_arlEventApps() && !m_addUpdateEventPart.getM_arlEventApps().isEmpty()){
					m_selectedApp = m_addUpdateEventPart.getM_arlEventApps().get(0);
				}
			}  else if(sortedList.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.PART_LOOKUP_LIST)){
				if(null != m_partLookupList && !m_partLookupList.isEmpty()){
					m_selectedPartLookupDVO = m_partLookupList.get(0);
				}
			}  else if(sortedList.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUPPLIER_LOOKUP_LIST)){
				if(null != m_supplierLookupList && !m_supplierLookupList.isEmpty()){
					m_selectedSupplierLookupDVO = m_supplierLookupList.get(0);
				}
			} else if(sortedList.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PART_APP_FROM_LIST)){
				if(null != m_eventAppFromList && !m_eventAppFromList.isEmpty()){
					m_selectedAppFrom = m_eventAppFromList.get(0);
				}
			} else if(sortedList.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PART_APP_TO_LIST)){
				if(null != m_eventAppToList && !m_eventAppToList.isEmpty()){
					m_selectedAppTo = m_eventAppToList.get(0);
				}
			} else if(sortedList.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PART_COST_FROM_LIST)){
				if(null != m_eventPartCostFromList && !m_eventPartCostFromList.isEmpty()){
					m_selectedPartCostFrom = m_eventPartCostFromList.get(0);
				}
			} else if(sortedList.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.EVENT_PART_COST_TO_LIST)){
				if(null != m_eventPartCostToList && !m_eventPartCostToList.isEmpty()){
					m_selectedPartCostTo = m_eventPartCostToList.get(0);
				}
			} 
		}
		logger.debug("\n Exiting sortListner() ");
	}
	
	public void addApplication(){
		logger.debug("\n Entering addApplication() ");
		int fromIndex = -1;
		if(null == m_eventAppFromList){
			m_eventAppFromList = new ArrayList<EventApplicationDVO>();
		}
		if(null == m_eventAppToList){
			m_eventAppToList = new ArrayList<EventApplicationDVO>();
		}
		if(null != m_selectedAppFrom){
			fromIndex = m_eventAppFromList.indexOf(m_selectedAppFrom);
			m_eventAppToList.add(m_selectedAppFrom);
			m_eventAppFromList.remove(m_selectedAppFrom);
			if(!m_eventAppFromList.isEmpty()){
				m_selectedAppFrom = new EventApplicationDVO();
				if(m_eventAppFromList.size()-1 >= fromIndex)
					m_selectedAppFrom = m_eventAppFromList.get(fromIndex); //0
				else
					m_selectedAppFrom = m_eventAppFromList.get(fromIndex-1);
			} else {
				m_selectedAppFrom = null;
			}
			if(null == m_selectedAppTo ){
				m_selectedAppTo = m_eventAppToList.get(0);
			}
		} else {
			addMessage(FacesMessage.SEVERITY_WARN, "Please select a record", null, null);
		}
		logger.debug("\n Exiting addApplication() ");
	}
	
	public void removeApplication(){
		logger.debug("\n Entering removeApplication() ");
		int toIndex = -1;
		if(null == m_eventAppFromList){
			m_eventAppFromList = new ArrayList<EventApplicationDVO>();
		}
		if(null == m_eventAppToList){
			m_eventAppToList = new ArrayList<EventApplicationDVO>();
		}
		if(null != m_selectedAppTo){
			toIndex = m_eventAppToList.indexOf(m_selectedAppTo);
			m_eventAppToList.remove(m_selectedAppTo);
			m_eventAppFromList.add(m_selectedAppTo);
			if(!m_eventAppToList.isEmpty()){
				m_selectedAppTo = new EventApplicationDVO();
				if(m_eventAppToList.size()-1 >= toIndex)
					m_selectedAppTo = m_eventAppToList.get(toIndex);//0
				else
					m_selectedAppTo = m_eventAppToList.get(toIndex-1);//0
			} else {
				m_selectedAppTo = null;
			}
			if(null == m_selectedAppFrom ){
				m_selectedAppFrom = m_eventAppFromList.get(0);
			}
		} else {
			addMessage(FacesMessage.SEVERITY_WARN, "Please select a record", null, null);
		}
		logger.debug("\n Exiting removeApplication() ");
	}
	
	public void addPartCost(){
		logger.debug("\n Entering addPartCost() ");
		int fromIndex = -1;
		if(null == m_eventPartCostToList){
			m_eventPartCostToList = new ArrayList<EventPartCostDVO>();
		}
		if(null == m_eventPartCostFromList){
			m_eventPartCostFromList = new ArrayList<EventPartCostDVO>();
		}
		if(null != m_selectedPartCostFrom){
			fromIndex = m_eventPartCostFromList.indexOf(m_selectedPartCostFrom);
			m_eventPartCostToList.add(m_selectedPartCostFrom);
			m_eventPartCostFromList.remove(m_selectedPartCostFrom);
			if(!m_eventPartCostFromList.isEmpty()){
				m_selectedPartCostFrom = new EventPartCostDVO();
				if(m_eventPartCostFromList.size()-1 >= fromIndex)
					m_selectedPartCostFrom = m_eventPartCostFromList.get(fromIndex);//0
				else
					m_selectedPartCostFrom = m_eventPartCostFromList.get(fromIndex-1);
			} else {
				m_selectedPartCostFrom = null;
			}
			if(null == m_selectedPartCostTo ){
				m_selectedPartCostTo = m_eventPartCostToList.get(0);
			}
		} else {
			addMessage(FacesMessage.SEVERITY_WARN, "Please select a record", null, null);
		}
		logger.debug("\n Exiting addPartCost() ");
	}
	
	public void removePartCost(){
		logger.debug("\n Entering removePartCost() ");
		int toIndex = -1;
		if(null == m_eventPartCostToList){
			m_eventPartCostToList = new ArrayList<EventPartCostDVO>();
		}
		if(null == m_eventPartCostFromList){
			m_eventPartCostFromList = new ArrayList<EventPartCostDVO>();
		}
		if(null != m_selectedPartCostTo){
			toIndex = m_eventPartCostToList.indexOf(m_selectedPartCostTo);
			m_eventPartCostToList.remove(m_selectedPartCostTo);
			m_eventPartCostFromList.add(m_selectedPartCostTo);
			if(!m_eventPartCostToList.isEmpty()){
				m_selectedPartCostTo = new EventPartCostDVO();
				if(m_eventPartCostToList.size()-1 >= toIndex)
					m_selectedPartCostTo = m_eventPartCostToList.get(toIndex);//0
				else
					m_selectedPartCostTo = m_eventPartCostToList.get(toIndex-1);
			} else {
				m_selectedPartCostTo = null;
			}
			if(null == m_selectedPartCostFrom ){
				m_selectedPartCostFrom = m_eventPartCostFromList.get(0);
			}
		} else {
			addMessage(FacesMessage.SEVERITY_WARN, "Please select a record", null, null);
		}
		logger.debug("\n Exiting removePartCost() ");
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
		m_strEventName = null!= eventName ? eventName.toUpperCase() : eventName;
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
		m_strEventDesc = null!= eventDesc ? eventDesc.toUpperCase() : eventDesc;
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
		m_strPartNo = null!= partNo ? partNo.toUpperCase() : partNo;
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
		m_strProcGrp = null!= procGrp ? procGrp.toUpperCase() : procGrp;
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
		m_strPartColor = null!= partColor ? partColor.toUpperCase() : partColor;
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
		m_strCostCategory = null!= costCategory ? costCategory.toUpperCase() : costCategory;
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
		m_strPlantCode = null!= plantCode ? plantCode.toUpperCase() : plantCode;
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
		m_strSupplierNumber = null!= supplierNumber ? supplierNumber.toUpperCase() : supplierNumber;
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
		m_strSupplierName = null!= supplierName ? supplierName.toUpperCase() : supplierName;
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
		m_strRptingCurrCode = null!= rptingCurrCode ? rptingCurrCode.toUpperCase() : rptingCurrCode;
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
		m_strPmtCurrCode = null!= pmtCurrCode ? pmtCurrCode.toUpperCase() : pmtCurrCode;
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
		m_strDesignSec = null!= designSec ? designSec.toUpperCase() : designSec;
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
		m_strCarryExc = null!= carryExc ? carryExc.toUpperCase() : carryExc;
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
		m_strEventType = null!= eventType ? eventType.toUpperCase() : eventType;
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
		m_strProductType = null!= productType ? productType.toUpperCase() : productType;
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
		m_selectedPart = null == part ? new EventPartDVO() : part;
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
	 * @return the eventPartService
	 */
	public EventPartService getEventPartService() {
		return eventPartService;
	}

	/**
	 * @param eventPartService the eventPartService to set
	 */
	public void setEventPartService(EventPartService eventPartService) {
		this.eventPartService = eventPartService;
	}

	/**
	 * @return the m_boolisAdd
	 */
	public Boolean getM_boolisAdd() {
		return m_boolisAdd;
	}

	/**
	 * @param add the m_boolisAdd to set
	 */
	public void setM_boolisAdd(Boolean add) {
		m_boolisAdd = add;
	}

	/**
	 * @return the m_selectedApp
	 */
	public EventApplicationDVO getM_selectedApp() {
		return m_selectedApp;
	}

	/**
	 * @param app the m_selectedApp to set
	 */
	public void setM_selectedApp(EventApplicationDVO app) {
		m_selectedApp = app;
	}

	/**
	 * @return the m_selectedCost
	 */
	public EventPartCostDVO getM_selectedCost() {
		return m_selectedCost;
	}

	/**
	 * @param cost the m_selectedCost to set
	 */
	public void setM_selectedCost(EventPartCostDVO cost) {
		m_selectedCost = cost;
	}

	/**
	 * @return the tabActiveIndex
	 */
	public Integer getTabActiveIndex() {
		return tabActiveIndex;
	}

	/**
	 * @param tabActiveIndex the tabActiveIndex to set
	 */
	public void setTabActiveIndex(Integer tabActiveIndex) {
		this.tabActiveIndex = tabActiveIndex;
	}

	/**
	 * @return the m_boolSecurityCheck
	 */
	public boolean isM_boolSecurityCheck() {
		return m_boolSecurityCheck;
	}

	/**
	 * @param securityCheck the m_boolSecurityCheck to set
	 */
	public void setM_boolSecurityCheck(boolean securityCheck) {
		m_boolSecurityCheck = securityCheck;
	}

	/**
	 * @return the m_boolIsEventPartEditable
	 */
	public boolean isM_boolIsEventPartEditable() {
		return m_boolIsEventPartEditable;
	}

	/**
	 * @param isEventPartEditable the m_boolIsEventPartEditable to set
	 */
	public void setM_boolIsEventPartEditable(boolean isEventPartEditable) {
		m_boolIsEventPartEditable = isEventPartEditable;
	}

	/**
	 * @return the m_boolIsPartAppEditable
	 */
	public boolean isM_boolIsPartAppEditable() {
		return m_boolIsPartAppEditable;
	}

	/**
	 * @param isPartAppEditable the m_boolIsPartAppEditable to set
	 */
	public void setM_boolIsPartAppEditable(boolean isPartAppEditable) {
		m_boolIsPartAppEditable = isPartAppEditable;
	}

	/**
	 * @return the m_boolIsPartCostEditable
	 */
	public boolean isM_boolIsPartCostEditable() {
		return m_boolIsPartCostEditable;
	}

	/**
	 * @param isPartCostEditable the m_boolIsPartCostEditable to set
	 */
	public void setM_boolIsPartCostEditable(boolean isPartCostEditable) {
		m_boolIsPartCostEditable = isPartCostEditable;
	}

	/**
	 * @return the m_addUpdateEventPart
	 */
	public EventPartDVO getM_addUpdateEventPart() {
		return m_addUpdateEventPart;
	}

	/**
	 * @param updateEventPart the m_addUpdateEventPart to set
	 */
	public void setM_addUpdateEventPart(EventPartDVO updateEventPart) {
		m_addUpdateEventPart = updateEventPart;
	}
	/**
	 * @return the m_copyFromPart
	 */
	public EventPartDVO getM_copyFromPart() {
		return m_copyFromPart;
	}

	/**
	 * @param fromPart the m_copyFromPart to set
	 */
	public void setM_copyFromPart(EventPartDVO fromPart) {
		m_copyFromPart = fromPart;
	}

	/**
	 * @return the m_copyToPart
	 */
	public EventPartDVO getM_copyToPart() {
		return m_copyToPart;
	}

	/**
	 * @param toPart the m_copyToPart to set
	 */
	public void setM_copyToPart(EventPartDVO toPart) {
		m_copyToPart = toPart;
	}

	/**
	 * @return the m_partLookupSearchDVO
	 */
	public PartLookupDVO getM_partLookupSearchDVO() {
		return m_partLookupSearchDVO;
	}

	/**
	 * @param lookupSearchDVO the m_partLookupSearchDVO to set
	 */
	public void setM_partLookupSearchDVO(PartLookupDVO lookupSearchDVO) {
		m_partLookupSearchDVO = lookupSearchDVO;
	}

	/**
	 * @return the m_partLookupList
	 */
	public List<PartLookupDVO> getM_partLookupList() {
		return m_partLookupList;
	}

	/**
	 * @param lookupList the m_partLookupList to set
	 */
	public void setM_partLookupList(List<PartLookupDVO> lookupList) {
		m_partLookupList = lookupList;
	}

	/**
	 * @return the m_selectedPartLookupDVO
	 */
	public PartLookupDVO getM_selectedPartLookupDVO() {
		return m_selectedPartLookupDVO;
	}

	/**
	 * @param partLookupDVO the m_selectedPartLookupDVO to set
	 */
	public void setM_selectedPartLookupDVO(PartLookupDVO partLookupDVO) {
		m_selectedPartLookupDVO = partLookupDVO;
	}

	/**
	 * @return the m_supplierLookupSearchDVO
	 */
	public SupplierLookupDVO getM_supplierLookupSearchDVO() {
		return m_supplierLookupSearchDVO;
	}

	/**
	 * @param lookupSearchDVO the m_supplierLookupSearchDVO to set
	 */
	public void setM_supplierLookupSearchDVO(SupplierLookupDVO lookupSearchDVO) {
		m_supplierLookupSearchDVO = lookupSearchDVO;
	}

	/**
	 * @return the m_supplierLookupList
	 */
	public List<SupplierLookupDVO> getM_supplierLookupList() {
		return m_supplierLookupList;
	}

	/**
	 * @param lookupList the m_supplierLookupList to set
	 */
	public void setM_supplierLookupList(List<SupplierLookupDVO> lookupList) {
		m_supplierLookupList = lookupList;
	}

	/**
	 * @return the m_selectedSupplierLookupDVO
	 */
	public SupplierLookupDVO getM_selectedSupplierLookupDVO() {
		return m_selectedSupplierLookupDVO;
	}

	/**
	 * @param supplierLookupDVO the m_selectedSupplierLookupDVO to set
	 */
	public void setM_selectedSupplierLookupDVO(SupplierLookupDVO supplierLookupDVO) {
		m_selectedSupplierLookupDVO = supplierLookupDVO;
	}

	/**
	 * @return the m_isPartCostBtnEnabled
	 */
	public boolean isM_isPartCostBtnEnabled() {
		return m_isPartCostBtnEnabled;
	}

	/**
	 * @param partCostBtnEnabled the m_isPartCostBtnEnabled to set
	 */
	public void setM_isPartCostBtnEnabled(boolean partCostBtnEnabled) {
		m_isPartCostBtnEnabled = partCostBtnEnabled;
	}

	/**
	 * @return the m_strConfirmationMsg
	 */
	public String getM_strConfirmationMsg() {
		return m_strConfirmationMsg;
	}

	/**
	 * @param confirmationMsg the m_strConfirmationMsg to set
	 */
	public void setM_strConfirmationMsg(String confirmationMsg) {
		m_strConfirmationMsg = confirmationMsg;
	}

	/**
	 * @return the m_boolIsChanged
	 */
	public boolean isM_boolIsChanged() {
		return m_boolIsChanged;
	}

	/**
	 * @param isChanged the m_boolIsChanged to set
	 */
	public void setM_boolIsChanged(boolean isChanged) {
		m_boolIsChanged = isChanged;
	}

	/**
	 * @return the m_boolIsCostChanged
	 */
	public boolean isM_boolIsCostChanged() {
		return m_boolIsCostChanged;
	}

	/**
	 * @param isCostChanged the m_boolIsCostChanged to set
	 */
	public void setM_boolIsCostChanged(boolean isCostChanged) {
		m_boolIsCostChanged = isCostChanged;
	}

	/**
	 * @return the m_displayMessage
	 */
	public FacesMessage getM_displayMessage() {
		return m_displayMessage;
	}

	/**
	 * @param message the m_displayMessage to set
	 */
	public void setM_displayMessage(FacesMessage message) {
		m_displayMessage = message;
	}

	/**
	 * @return the m_strActionType
	 */
	public String getM_strActionType() {
		return m_strActionType;
	}

	/**
	 * @param actionType the m_strActionType to set
	 */
	public void setM_strActionType(String actionType) {
		m_strActionType = actionType;
	}

	/**
	 * @return the m_strButtonName
	 */
	public String getM_strButtonName() {
		return m_strButtonName;
	}

	/**
	 * @param buttonName the m_strButtonName to set
	 */
	public void setM_strButtonName(String buttonName) {
		m_strButtonName = buttonName;
	}

	/**
	 * @return the checkFlagMap
	 */
	public HashMap<String, Boolean> getCheckFlagMap() {
		return checkFlagMap;
	}

	/**
	 * @param checkFlagMap the checkFlagMap to set
	 */
	public void setCheckFlagMap(HashMap<String, Boolean> checkFlagMap) {
		this.checkFlagMap = checkFlagMap;
	}

	/**
	 * @return the m_eventAppFromList
	 */
	public List<EventApplicationDVO> getM_eventAppFromList() {
		return m_eventAppFromList;
	}

	/**
	 * @param appFromList the m_eventAppFromList to set
	 */
	public void setM_eventAppFromList(List<EventApplicationDVO> appFromList) {
		m_eventAppFromList = appFromList;
	}

	/**
	 * @return the m_selectedAppFrom
	 */
	public EventApplicationDVO getM_selectedAppFrom() {
		return m_selectedAppFrom;
	}

	/**
	 * @param appFrom the m_selectedAppFrom to set
	 */
	public void setM_selectedAppFrom(EventApplicationDVO appFrom) {
		m_selectedAppFrom = appFrom;
	}

	/**
	 * @return the m_eventAppToList
	 */
	public List<EventApplicationDVO> getM_eventAppToList() {
		return m_eventAppToList;
	}

	/**
	 * @param appToList the m_eventAppToList to set
	 */
	public void setM_eventAppToList(List<EventApplicationDVO> appToList) {
		m_eventAppToList = appToList;
	}

	/**
	 * @return the m_selectedAppTo
	 */
	public EventApplicationDVO getM_selectedAppTo() {
		return m_selectedAppTo;
	}

	/**
	 * @param appTo the m_selectedAppTo to set
	 */
	public void setM_selectedAppTo(EventApplicationDVO appTo) {
		m_selectedAppTo = appTo;
	}

	/**
	 * @return the m_eventPartCostFromList
	 */
	public List<EventPartCostDVO> getM_eventPartCostFromList() {
		return m_eventPartCostFromList;
	}

	/**
	 * @param partCostFromList the m_eventPartCostFromList to set
	 */
	public void setM_eventPartCostFromList(List<EventPartCostDVO> partCostFromList) {
		m_eventPartCostFromList = partCostFromList;
	}

	/**
	 * @return the m_selectedPartCostFrom
	 */
	public EventPartCostDVO getM_selectedPartCostFrom() {
		return m_selectedPartCostFrom;
	}

	/**
	 * @param partCostFrom the m_selectedPartCostFrom to set
	 */
	public void setM_selectedPartCostFrom(EventPartCostDVO partCostFrom) {
		m_selectedPartCostFrom = partCostFrom;
	}

	/**
	 * @return the m_eventPartCostToList
	 */
	public List<EventPartCostDVO> getM_eventPartCostToList() {
		return m_eventPartCostToList;
	}

	/**
	 * @param partCostToList the m_eventPartCostToList to set
	 */
	public void setM_eventPartCostToList(List<EventPartCostDVO> partCostToList) {
		m_eventPartCostToList = partCostToList;
	}

	/**
	 * @return the m_selectedPartCostTo
	 */
	public EventPartCostDVO getM_selectedPartCostTo() {
		return m_selectedPartCostTo;
	}

	/**
	 * @param partCostTo the m_selectedPartCostTo to set
	 */
	public void setM_selectedPartCostTo(EventPartCostDVO partCostTo) {
		m_selectedPartCostTo = partCostTo;
	}

	/**
	 * @return the m_intCopyTabIndex
	 */
	public int getM_intCopyTabIndex() {
		return m_intCopyTabIndex;
	}

	/**
	 * @param copyTabIndex the m_intCopyTabIndex to set
	 */
	public void setM_intCopyTabIndex(int copyTabIndex) {
		m_intCopyTabIndex = copyTabIndex;
	}

	/**
	 * @return the m_hmpCopyPaymentCurr
	 */
	public LinkedHashMap getM_hmpCopyPaymentCurr() {
		return m_hmpCopyPaymentCurr;
	}

	/**
	 * @param copyPaymentCurr the m_hmpCopyPaymentCurr to set
	 */
	public void setM_hmpCopyPaymentCurr(LinkedHashMap copyPaymentCurr) {
		m_hmpCopyPaymentCurr = copyPaymentCurr;
	}

	/**
	 * @return the m_strConfirmationMsgUpd
	 */
	public String getM_strConfirmationMsgUpd() {
		return m_strConfirmationMsgUpd;
	}

	/**
	 * @param confirmationMsgUpd the m_strConfirmationMsgUpd to set
	 */
	public void setM_strConfirmationMsgUpd(String confirmationMsgUpd) {
		m_strConfirmationMsgUpd = confirmationMsgUpd;
	}

	/**
	 * @return the m_strConfirmationMsgDel
	 */
	public String getM_strConfirmationMsgDel() {
		return m_strConfirmationMsgDel;
	}

	/**
	 * @param confirmationMsgDel the m_strConfirmationMsgDel to set
	 */
	public void setM_strConfirmationMsgDel(String confirmationMsgDel) {
		m_strConfirmationMsgDel = confirmationMsgDel;
	}

	/**
	 * @return the m_strConfirmationMsgCpy
	 */
	public String getM_strConfirmationMsgCpy() {
		return m_strConfirmationMsgCpy;
	}

	/**
	 * @param confirmationMsgCpy the m_strConfirmationMsgCpy to set
	 */
	public void setM_strConfirmationMsgCpy(String confirmationMsgCpy) {
		m_strConfirmationMsgCpy = confirmationMsgCpy;
	}

	/**
	 * @return the m_strConfirmationMsgUpdApp
	 */
	public String getM_strConfirmationMsgUpdApp() {
		return m_strConfirmationMsgUpdApp;
	}

	/**
	 * @param confirmationMsgUpdApp the m_strConfirmationMsgUpdApp to set
	 */
	public void setM_strConfirmationMsgUpdApp(String confirmationMsgUpdApp) {
		m_strConfirmationMsgUpdApp = confirmationMsgUpdApp;
	}

	/**
	 * @return the m_strConfirmationMsgUpdCst
	 */
	public String getM_strConfirmationMsgUpdCst() {
		return m_strConfirmationMsgUpdCst;
	}

	/**
	 * @param confirmationMsgUpdCst the m_strConfirmationMsgUpdCst to set
	 */
	public void setM_strConfirmationMsgUpdCst(String confirmationMsgUpdCst) {
		m_strConfirmationMsgUpdCst = confirmationMsgUpdCst;
	}

	/**
	 * @return the m_strConfirmationMsgAddAct
	 */
	public String getM_strConfirmationMsgAddAct() {
		return m_strConfirmationMsgAddAct;
	}

	/**
	 * @param confirmationMsgAddAct the m_strConfirmationMsgAddAct to set
	 */
	public void setM_strConfirmationMsgAddAct(String confirmationMsgAddAct) {
		m_strConfirmationMsgAddAct = confirmationMsgAddAct;
	}

	/**
	 * @return the m_strConfirmationMsgUpdAct
	 */
	public String getM_strConfirmationMsgUpdAct() {
		return m_strConfirmationMsgUpdAct;
	}

	/**
	 * @param confirmationMsgUpdAct the m_strConfirmationMsgUpdAct to set
	 */
	public void setM_strConfirmationMsgUpdAct(String confirmationMsgUpdAct) {
		m_strConfirmationMsgUpdAct = confirmationMsgUpdAct;
	}

	public boolean isM_bolIsSupply() {
		return m_bolIsSupply;
	}

	public void setM_bolIsSupply(boolean isSupply) {
		m_bolIsSupply = isSupply;
	}

	public ArrayList<EventPartDVO> getM_eventPartListFinal() {
		return m_eventPartListFinal;
	}

	public void setM_eventPartListFinal(ArrayList<EventPartDVO> partListFinal) {
		m_eventPartListFinal = partListFinal;
	}
	
	public void maintainEventApplicationApplyClicked(){
		if(validateAppList(m_addUpdateEventPart.getM_arlEventApps())){
			RequestContext.getCurrentInstance().execute("PF('confirmDialogApply').show();");
		}
	}
	String [] priorBudgetEventAndRev=null;
	String priorBudgetEventFreezCheck=null;
	public void validateActualEventIsAttachedToBudget(){ 
		logger.debug("\n Entering validateActualEventIsAttachedToBudget() ");
		EventPartDVO eventPartDVO =new EventPartDVO();
		
		RequestDVO requestDVO = instantiateRequestDVO();
		eventPartDVO.setM_strEventName(m_addUpdateEventPart.getM_strEventName());
		eventPartDVO.setM_intRevNum(m_addUpdateEventPart.getM_intRevNum());
		requestDVO.setM_abstractDVO(eventPartDVO);
		//validate the event is actual event and if actual then it is attached to any budget event or not
		try{
			String eventType = eventPartService.validateEventIsActualOrBudget(requestDVO);
			if(eventType!=null && "MPCE".equalsIgnoreCase(eventType)){
				//TODO- Changes to be moved after UC 9 is moved 
				//Un-comment this code once 'Load Budget Event' use case is moved to production
				
				 
				
				//Remove below function call after above code is uncommented
				updateEventApplication("FALSE");
			}else if(eventType!=null && "BUCE".equalsIgnoreCase(eventType)){
				//System shall calculate the Impact amount for budget event and should consider Cross Referenced MTO.
				//1.	It should be consider only when BOM maintenance to done for budget event or for attached budget event as well?
				//2.	And how it should take place in business logic and where to reflect this calcutaion changes?
				//COMPUTE FCBPV-PART-PROD-VEH-QTY = (FCEPA-PART-QTY  *     
				//FCBPU-MONTH-PLAN-QTY)  *     
				//(FCEPA-SHARE-RATE-PERCENT / 100) 
				//COMPUTE FCBPV-FISCAL-VEH-QTY    = (FCEPA-PART-QTY    *   
				//       (Total of Month-plan-qty for 12 months  month plan qty) *   
				// (FCEPA-SHARE-RATE-PERCENT / 100)
				updateEventApplication("FALSE");

			}else{
				updateEventApplication("FALSE");
			}
		}
		catch(ApplicationException e){
			handleApplicationException(e);
		}

		logger.debug("\n Exiting validateActualEventIsAttachedToBudget() ");
	}
	

public String getM_strValidateActualAttachedToBudgetMessage() {
	return m_strValidateActualAttachedToBudgetMessage;
}

public void setM_strValidateActualAttachedToBudgetMessage(
		String validateActualAttachedToBudgetMessage) {
	m_strValidateActualAttachedToBudgetMessage = validateActualAttachedToBudgetMessage;
}

}

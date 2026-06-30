package com.honda.cart2.dataaccess.eventcreation;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager; import org.apache.logging.log4j.Logger;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.honda.cart2.common.dataaccess.DAOHelper;
import com.honda.cart2.common.dvo.HashMapDVO;
import com.honda.cart2.common.dvo.KeyValuePairDVO;
import com.honda.cart2.common.dvo.ListDVO;
import com.honda.cart2.common.dvo.RequestDVO;
import com.honda.cart2.common.dvo.ResponseDVO;
import com.honda.cart2.common.dvo.UserInfoDVO;
import com.honda.cart2.common.exception.ApplicationException;
import com.honda.cart2.common.util.ApplicationConstantsIF;
import com.honda.cart2.common.util.Utility;
import com.ibm.xtq.xslt.xylem.instructions.NegationInstruction;

/**
 * @author vcc89569
 *
 */

@Component
public class EventCreationDAO extends DAOHelper implements EventCreationSQLIF, Serializable {
	
	private String CLASS_NAME = EventCreationDAO.class.getName();
    private ResponseDVO responseDVO = null;
    private EventDVO eventDVO = null;
    private static Logger logger = LogManager.getLogger(EventCreationDAO.class);
    
    public ResponseDVO populateDropDown() throws ApplicationException {
        String location = CLASS_NAME + ".populateDropdowns()";
        logger.debug("Entered : " + location);
        responseDVO = new ResponseDVO();
        
        ArrayList arlModelList = new ArrayList();
        ArrayList arlEventStageList = new ArrayList();
        ArrayList arlDoorCodeList = new ArrayList();
       
        try{
        	arlModelList = (ArrayList) getJdbcTemplateObject().queryForList(EventCreationSQLIF.EVENT_MODEL_CODE_DD);
        	arlEventStageList = (ArrayList) getJdbcTemplateObject().queryForList(EventCreationSQLIF.EVENT_STAGE_CODE_DD);
        	arlDoorCodeList = (ArrayList) getJdbcTemplateObject().queryForList(EventCreationSQLIF.DOOR_CODE_DD);

            HashMap hMap = new HashMap();
            hMap.put(ApplicationConstantsIF.HMAP_KEY.MODEL,arlModelList);
            hMap.put(ApplicationConstantsIF.HMAP_KEY.EVENT_STAGE,arlEventStageList);
            hMap.put(ApplicationConstantsIF.HMAP_KEY.DOOR_CODE,arlDoorCodeList);
            HashMapDVO hashMapDVO = new HashMapDVO();
            hashMapDVO.setM_hmpMap(hMap);
            responseDVO.setM_abstractDVO(hashMapDVO);          
        }catch(Exception exception){
			throwDatabaseException(exception);
		}
        logger.debug("Exiting : " + location);
        return responseDVO;
    }
	
	public void deleteEvent(RequestDVO requestDVO) throws ApplicationException{
		// TODO Auto-generated method stub
		logger.debug("\n Entering deleteEvent()");
		
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		String sqlCode = "";
		String sqlMsg = "";
		EventDVO inDVO = (EventDVO)requestDVO.getM_abstractDVO();
		if(null != requestDVO.getM_userInfoDVO())
			userInfoDVO = requestDVO.getM_userInfoDVO();
		try{
		int nUpdatedRow = getJdbcTemplateObject().update(replaceSchemaNames(" CALL --PROC_SCHEMA--.FCS701P (?, ?, ?, ?, ?)"), inDVO.getM_strEventName(), 
																			    new BigDecimal(inDVO.getM_nEventRevision()),
																			    userInfoDVO.getM_strUserLogonId(),
																			    sqlCode,
																			    sqlMsg);
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		
		logger.debug("\n Exiting deleteEvent()");
		
	}
	
	
	/**
	 * This method is used for searching Event Stages
	 * @param requestDVO
	 * @return
	 */

	public ResponseDVO searchEventStages(RequestDVO requestDVO) throws ApplicationException{
		
		logger.debug("\n Entering searchEventStages()");
		
		ResponseDVO responseDVO = new ResponseDVO();
		ListDVO listDVO = new ListDVO();
		HashMapDVO hmdvo = new HashMapDVO();
		Map parameters = new HashMap();
		List<EventStagesDVO> outList = new ArrayList<EventStagesDVO>();
		EventStagesDVO inDVO = (EventStagesDVO)requestDVO.getM_abstractDVO();
		
		String whereClause = "";
		String orderByClause = "  ORDER BY CODE_NAME,  ABBR_CDE_DESC_TEXT ";
			
		if(inDVO.getM_strEventStageCode() == null || inDVO.getM_strEventStageCode().equalsIgnoreCase(""))
			whereClause = whereClause+" TRIM(COD.CODE) LIKE '%' ";
		else
			whereClause = whereClause+" TRIM(COD.CODE) LIKE '%"+Utility.trimIfString(inDVO.getM_strEventStageCode())+"%' ";
		
		if(inDVO.getM_strEventStageDesc() == null || inDVO.getM_strEventStageDesc().equalsIgnoreCase(""))
			whereClause = whereClause+" AND COD.CODE_DESC_TEXT LIKE '%' ";
		else
			whereClause = whereClause+" AND COD.CODE_DESC_TEXT LIKE '%"+Utility.trimIfString(inDVO.getM_strEventStageDesc())+"%' ";
		
		try{
		String query = SEARCH_EVENT_STAGE_QUERY+" AND "+whereClause+orderByClause;
		List<Map<String,Object>> results = getJdbcTemplateObject().queryForList(query);
		
		for(Map map : results){
			
			EventStagesDVO dvo = new EventStagesDVO();
			dvo.setM_strEventStageCode(((String)map.get("CODE")).trim());
			dvo.setM_strEventStageDesc(((String)map.get("CODE_DESC_TEXT")).trim());
			dvo.setM_strCollSeq(((String)map.get("ABBR_CDE_DESC_TEXT")).trim());
			
			outList.add(dvo);
		}
		
		;
		
		HashMap<String, Object> hmpMap = new HashMap<String, Object>();
		hmpMap.put("cmslist", outList);
		
		hmdvo.setM_hmpMap(hmpMap );

		responseDVO.setM_abstractDVO(hmdvo);
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting searchEventStages()");
		
		return responseDVO;
	}

	
	public void addEventStage(RequestDVO requestDVO)
			throws ApplicationException {
		// TODO Auto-generated method stub
		logger.debug("\n Entering addEventStage()");
		try {
			EventStagesDVO inDVO = (EventStagesDVO) requestDVO
					.getM_abstractDVO();
			UserInfoDVO userInfoDVO = new UserInfoDVO();
			if(null != requestDVO.getM_userInfoDVO())
				userInfoDVO = requestDVO.getM_userInfoDVO();
			getJdbcTemplateObject().update(
					ADD_EVENT_STAGE,
					new Object[] { inDVO.getM_strEventStageCode(),
							inDVO.getM_strCollSeq(),
							inDVO.getM_strEventStageDesc(), userInfoDVO.getM_strUserLogonId() });
		} catch (Exception exception) {
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting addEventStage()");

	}
	public void updateEventStage(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		logger.debug("\n Entering updateEventStage()");
		try{
		EventStagesDVO inDVO = (EventStagesDVO)requestDVO.getM_abstractDVO();
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		if(null != requestDVO.getM_userInfoDVO())
			userInfoDVO = requestDVO.getM_userInfoDVO();
		getJdbcTemplateObject().update(UPDATE_EVENT_STAGE,new Object[]{inDVO.getM_strCollSeq(),inDVO.getM_strEventStageDesc(),userInfoDVO.getM_strUserLogonId(),inDVO.getM_strEventStageCode()});
	}catch(Exception exception){
		throwDatabaseException(exception);
	}
		logger.debug("\n Exiting updateEventStage()");
		
	}
	public void deleteEventStage(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		logger.debug("\n Entering deleteEventStage()");
		try{
		EventStagesDVO inDVO = (EventStagesDVO)requestDVO.getM_abstractDVO();
		
		getJdbcTemplateObject().update(DELETE_EVENT_STAGE,new Object[]{inDVO.getM_strEventStageCode()});
	}catch(Exception exception){
		throwDatabaseException(exception);
	}
		logger.debug("\n Exiting deleteEventStage()");
		
	}
	
	public List<RequestedApplicationDVO> getSelectedRequestedApplicationDetails(RequestDVO requestDVO) throws ApplicationException{
		List<RequestedApplicationDVO> applicationList = new ArrayList<RequestedApplicationDVO>();
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		List<Map<String,Object>> results = null;
		int dvoID = 0;
		try{
		results = getJdbcTemplateObject().queryForList(SELECTED_APPLICATIONS_LIST, new Object[] {eventDVO.getM_strEventName(),eventDVO.getM_nEventRevision()});
		for(Map map : results){
			
			RequestedApplicationDVO requestedApplicationDVO = new RequestedApplicationDVO();
			
			requestedApplicationDVO.setM_nDVOId(dvoID++);
			requestedApplicationDVO.setM_strEventName(Utility.trimStringValue(((String)map.get("PH_COST_EVENT_NAME"))));
			requestedApplicationDVO.setM_nRevision(Integer.valueOf((map.get("EVENT_REV_NO").toString().trim())));
			requestedApplicationDVO.setM_strModel(Utility.trimStringValue(((String)map.get("TGT_MODEL_DEV_CODE"))));
			requestedApplicationDVO.setM_strPlant(Utility.trimStringValue(((String)map.get("TGT_PLANT_LOC_CODE"))));
			requestedApplicationDVO.setM_strMTCType(Utility.trimStringValue(((String)map.get("MTC_TYPE"))));
			requestedApplicationDVO.setM_strMTCOption(Utility.trimStringValue(((String)map.get("MTC_OPTION"))));
			requestedApplicationDVO.setM_strPartColorCode(Utility.trimStringValue(((String)map.get("PART_COLOR_CODE"))));
			requestedApplicationDVO.setM_strPrevTGTPTCode(Utility.trimStringValue(((String)map.get("PREV_TGT_PT_CODE"))));
			requestedApplicationDVO.setM_strPrevTGTModCode(Utility.trimStringValue(((String)map.get("PREV_TGT_MOD_CODE"))));
			requestedApplicationDVO.setM_strPrevMTCType(Utility.trimStringValue(((String)map.get("PREV_MTC_TYPE"))));
			requestedApplicationDVO.setM_strPrevMTCOption(Utility.trimStringValue(((String)map.get("PREV_MTC_OPTION"))));
			requestedApplicationDVO.setM_strPrevPTColorCode(Utility.trimStringValue(((String)map.get("PREV_PT_COLOR_CODE"))));
			
			
			applicationList.add(requestedApplicationDVO);
		}

		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return applicationList;
	}
	
	public List<SourceDVO> getAvailableEventList(RequestDVO requestDVO) throws ApplicationException{
		List<SourceDVO> availableEventList = new ArrayList<SourceDVO>();
		List<Map<String,Object>> results = null;
		EventDVO eventDVO = (EventDVO) requestDVO.getM_abstractDVO();
		String eventDept = "";
		int count= 0;
		try{
			/**
			 * Project Id: PR03601 CART 2 Phase 2.
			 * Changes: 
			 * 1. Added param to fetch MP events specific to the event being created.
			 * 2. Begin Date set using the previous events end date and daily cost load date.
			 */
		if(eventDVO.getM_strEventName().trim().contains("AUT")){
			eventDept = "%ACT%";
		}else if(eventDVO.getM_strEventName().trim().contains("PSP")){
			eventDept = "%PSP%";
		}else if(eventDVO.getM_strEventName().trim().contains("MEX")){
			eventDept = "%MEX%";
		}
		
		if(eventDVO.getM_strEventType().trim().equals("BUCE")){
			results = getJdbcTemplateObject().queryForList(replaceSchemaNames(BUDGET_MAINT_LOAD_1), new Object[] {eventDept});	

			if(null!=results){
				SourceDVO sourceDVO;
				//int count= 0;
				for(Map map : results){
					
						sourceDVO = new SourceDVO();
						sourceDVO.setM_strPriorEventName(Utility.trimStringValue(((String)map.get("PH_COST_EVENT_NAME"))));
						sourceDVO.setM_strEventDesc(Utility.trimStringValue(((String)map.get("PH_COST_EVENT_TEXT"))));
						sourceDVO.setM_nPriorEventRevision(Integer.valueOf((map.get("EVENT_REV_NO").toString().trim())));
						sourceDVO.setM_nSourceID(count++);
						availableEventList.add(sourceDVO);
				}
			}
		}else {
		
		results = getJdbcTemplateObject().queryForList(AVAILABLE_EVENTS, new Object[] {
				"%"+eventDVO.getM_strMassProdCustomID()+"%"
		});
		
		for(Map map : results){
			
			SourceDVO sourceDVO = new SourceDVO();
			sourceDVO.setM_strPriorEventName(Utility.trimStringValue(((String)map.get("PH_COST_EVENT_NAME"))));
			sourceDVO.setM_strEventDesc(Utility.trimStringValue(((String)map.get("PH_COST_EVENT_TEXT"))));
			sourceDVO.setM_nPriorEventRevision(Integer.valueOf((map.get("EVENT_REV_NO").toString().trim())));
			sourceDVO.setM_strPreviousEventEndDate(map.get("END_TIMESTAMP"));
			sourceDVO.setM_nSourceID(count++);
			
			availableEventList.add(sourceDVO);
		//CPT-1726 start - NM event as base in Monthly
		}
		}
		if(!eventDVO.getM_strEventType().trim().equals("BUCE")){
			results = getJdbcTemplateObject().queryForList(replaceSchemaNames(FETCH_NEW_MODEL_EVENTS), new Object[] {});
			if(null!=results){
				SourceDVO sourceDVO;
				//int countNM= 0;
				for(Map map : results){
					//Only Events which have the check box 'Do not include in Event Popup List' unchecked has to be displayed which is denoted by column 'EVENT_VISIBLE_CODE'(1 means checked and 0/null means unchecked)
					if(null==map.get("EVENT_VISIBLE_CODE") || !StringUtils.equals(map.get("EVENT_VISIBLE_CODE").toString(), "1")){
						sourceDVO = new SourceDVO();
						sourceDVO.setM_strPriorEventName(Utility.trimStringValue(((String)map.get("EVENT_NAME"))));
						sourceDVO.setM_strEventDesc(Utility.trimStringValue(((String)map.get("EVENT_DESC"))));
						if(null!=map.get("EVENT_REV_NO"))
							sourceDVO.setM_nPriorEventRevision(Integer.valueOf((map.get("EVENT_REV_NO").toString().trim())));
						sourceDVO.setM_strEventLoaded(Utility.trimStringValue(((String)map.get("EVENT_LOADED"))));
						sourceDVO.setM_nSourceID(count++);

						availableEventList.add(sourceDVO);
					}
				}
			}
		}
		//CPT-1726 END
	
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return availableEventList;
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * This method compare the events end date with the daily cost load date for the event and pickup the latest of two as the begin date for which event is being created.
	 * In case prior event's end date is not available then use the daily cost load date as the event begin date.
	 * In case non of the above mentioned date are present then set the event load date as the event begin date.
	 * @param priorEventEndDate
	 * @param priorEventName
	 * @param priorEventRevNo
	 * @return
	 * @throws ApplicationException
	 */
	public String compareEventEndDateDailyCostLoadDate(Object priorEventEndDate, String priorEventName, int priorEventRevNo) throws ApplicationException{
		String eventBeginDate=null;
		try{
			Date eventBeginTstp = priorEventEndDate!=null ? (Date) priorEventEndDate : null;
			List<Map<String,Object>> results = null;
			Date dailyCostLoadDate = null;
			Date eventLoadDate = null;

			//Fetch latest daily cost load date for an Event.
			//TODO - Commented this block as FCCD1 table is not present in PROD as this functionality is not being moved in this release.
			//COMMENTED for FCCD1 START
			results = getJdbcTemplateObject().queryForList(
					FETCH_DAILY_COST_LOAD_DATE, 
					new Object[] {priorEventName, priorEventRevNo}
				);
			if(null!=results && !results.isEmpty()){
				dailyCostLoadDate = (Date) results.get(0).get("DAILY_COST_LOAD_DATE");
			}
			//COMMENTED for FCCD1 END
			
			//Remove and un-comment the above block
			//Temporary code block to fetch the Load date as the daily cost load date. START
			
			//Temporary code block to fetch the Load date as the daily cost load date. END
			
			//Below code may seem redundant but kept as this logic shall be fully functional once Phase 2 is out.
			if(null!=eventBeginTstp && null!=dailyCostLoadDate){
				eventBeginDate = Utility.convertFromUtilDateToStr(
						StringUtils.equals(Utility.compareDates(eventBeginTstp, dailyCostLoadDate, "yyyy-MM-dd HH:mm:ss"),
						ApplicationConstantsIF.DATE_COMPARE.GREATERTHAN.value) ? eventBeginTstp : dailyCostLoadDate
								,"yyyy-MM-dd HH:mm:ss");
			} else if(null!=dailyCostLoadDate && null==eventBeginTstp) {
				eventBeginDate = Utility.convertFromUtilDateToStr(dailyCostLoadDate ,"yyyy-MM-dd HH:mm:ss");
			} else if(null!=eventBeginTstp && null==dailyCostLoadDate) {
				eventBeginDate = Utility.convertFromUtilDateToStr(eventBeginTstp ,"yyyy-MM-dd HH:mm:ss");
			} else if(null==eventBeginTstp && null==dailyCostLoadDate) {
				/*This else condition added to pick up Event Load Date only in case we do not have the prior event End date and Daily cost load date. 
				  This may happen only in case of event created prior to Phase 2 release.*/ 
				
				results = getJdbcTemplateObject().queryForList(
						FETCH_EVENT_LOAD_DATE, 
						new Object[] {priorEventName, priorEventRevNo}
					);
				if(null!=results && !results.isEmpty()){
					eventLoadDate = (Date) results.get(0).get("EVENT_LOAD_DATE");
				}
				eventBeginDate = Utility.convertFromUtilDateToStr(eventLoadDate ,"yyyy-MM-dd HH:mm:ss");
			}
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return eventBeginDate;
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * This method fetches the event Load date.
	 * @param priorEventName
	 * @param priorEventRevNo
	 * @return
	 * @throws ApplicationException
	 */
	public String fetchEventLoadDate(String eventName, int eventRevNo) throws ApplicationException{
		String strEventLoadDate=null;
		try{
			List<Map<String,Object>> results = null;
			Date eventLoadDate = null;

			//Fetch load date for an Event.
			results = getJdbcTemplateObject().queryForList(
					FETCH_EVENT_LOAD_DATE, 
					new Object[] {eventName, eventRevNo}
				);
			if(null!=results && !results.isEmpty()){
				eventLoadDate = (Date) results.get(0).get("EVENT_LOAD_DATE");
				strEventLoadDate = Utility.convertFromUtilDateToStr(eventLoadDate ,"yyyy-MM-dd HH:mm:ss");
			}
			
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return strEventLoadDate;
	}
	
	private Date addOneSec(Date dateToAddSec){

		Calendar calendar = Calendar.getInstance();
	    calendar.setTime(dateToAddSec);
		calendar.add(Calendar.SECOND, 1);
		return new Date(calendar.getTime().getTime());
	}
	
	
	public List<SourceDVO> getSelectedPartEventList(RequestDVO requestDVO) throws ApplicationException{
		List<SourceDVO> selectedPartEventList = new ArrayList<SourceDVO>();
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		List<Map<String,Object>> results = null;
		try{
		results = getJdbcTemplateObject().queryForList(PART_SOURCE_SELECTED_EVENTS, new Object[] {eventDVO.getM_strEventName(),eventDVO.getM_nEventRevision()});
		int count= 0;
		for(Map map : results){
			
			SourceDVO sourceDVO = new SourceDVO();

			sourceDVO.setM_nSeqNumber(Integer.valueOf((map.get("SEQ_NO").toString().trim())));
			sourceDVO.setM_strPriorEventName(Utility.trimStringValue(((String)map.get("PRIOR_EVENT_NAME"))));
			sourceDVO.setM_strEventDesc(Utility.trimStringValue(((String)map.get("PH_COST_EVENT_TEXT"))));
			sourceDVO.setM_nPriorEventRevision(Integer.valueOf((map.get("PRIOR_EVENT_REV_NO").toString().trim())));
			sourceDVO.setM_nSourceID(count++);
			selectedPartEventList.add(sourceDVO);
		}
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return selectedPartEventList;
	}
	
	public List<SourceDVO> getSelectedCostEventList(RequestDVO requestDVO) throws ApplicationException{
		List<SourceDVO> selectedCostEventList = new ArrayList<SourceDVO>();
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		List<Map<String,Object>> results = null;
		try{
		results = getJdbcTemplateObject().queryForList(COST_SOURCE_SELECTED_EVENTS, new Object[] {
				eventDVO.getM_strEventName(),eventDVO.getM_nEventRevision()});
		int count= 0;
		for(Map map : results){
			
			SourceDVO sourceDVO = new SourceDVO();

			sourceDVO.setM_nSeqNumber(Integer.valueOf((map.get("SEQ_NO").toString().trim())));
			sourceDVO.setM_strPriorEventName(Utility.trimStringValue(((String)map.get("PRIOR_EVENT_NAME"))));
			sourceDVO.setM_nPriorEventRevision(Integer.valueOf((map.get("PRIOR_EVENT_REV_NO").toString().trim())));
			sourceDVO.setM_strCatCode(Utility.trimStringValue(((String)map.get("PRIOR_COSTCAT_CODE"))));
			sourceDVO.setM_strEventDesc(Utility.trimStringValue(((String)map.get("PH_COST_EVENT_TEXT"))));
			sourceDVO.setM_strPreviousEventEndDate(map.get("END_TIMESTAMP"));
			sourceDVO.setM_nSourceID(count++);
			
			
			selectedCostEventList.add(sourceDVO);
		}
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return selectedCostEventList;
	}
	
	public List<SourceDVO> getSelectedCostEventForActToBud(RequestDVO requestDVO) throws ApplicationException{
		List<SourceDVO> selectedCostEventList = new ArrayList<SourceDVO>();
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		List<Map<String,Object>> results = null;
		try{
		results = getJdbcTemplateObject().queryForList(COST_SOURCE_SELECTED_EVENTS_ACT_TO_BUD, new Object[] {
				eventDVO.getM_strEventName(),eventDVO.getM_nEventRevision()});
		int count= 0;
		for(Map map : results){
			
			SourceDVO sourceDVO = new SourceDVO();

			sourceDVO.setM_nSeqNumber(Integer.valueOf((map.get("SEQ_NO").toString().trim())));
			sourceDVO.setM_strPriorEventName(Utility.trimStringValue(((String)map.get("PRIOR_EVENT_NAME"))));
			sourceDVO.setM_nPriorEventRevision(Integer.valueOf((map.get("PRIOR_EVENT_REV_NO").toString().trim())));
			sourceDVO.setM_strCatCode(Utility.trimStringValue(((String)map.get("PRIOR_COSTCAT_CODE"))));
			sourceDVO.setM_strEventDesc(Utility.trimStringValue(((String)map.get("PH_COST_EVENT_TEXT"))));
			sourceDVO.setM_strPreviousEventEndDate(map.get("END_TIMESTAMP"));
			sourceDVO.setM_nSourceID(count++);
			
			
			selectedCostEventList.add(sourceDVO);
		}
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return selectedCostEventList;
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * This method fetches the selected events.
	 * @param requestDVO
	 * @return
	 * @throws ApplicationException
	 */
	public List<SourceDVO> getSelectedCostSourceNewModelEventList(RequestDVO requestDVO) throws ApplicationException{
		List<SourceDVO> selectedCostEventList = new ArrayList<SourceDVO>();
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		List<Map<String,Object>> results = null;
		try{
		results = getJdbcTemplateObject().queryForList(replaceSchemaNames(COST_SOURCE_NEW_MODEL_SELECTED_EVENTS), new Object[] {
				eventDVO.getM_strEventName(),eventDVO.getM_nEventRevision(), ApplicationConstantsIF.APP_CONSTANTS.EVENT_SOURCE_CODE_NEW_MODEL});
		int count= 0;
		for(Map map : results){
			
			SourceDVO sourceDVO = new SourceDVO();

			sourceDVO.setM_nSeqNumber(Integer.valueOf((map.get("SEQ_NO").toString().trim())));
			sourceDVO.setM_strPriorEventName(Utility.trimStringValue(((String)map.get("PRIOR_EVENT_NAME"))));
			sourceDVO.setM_nPriorEventRevision(Integer.valueOf((map.get("PRIOR_EVENT_REV_NO").toString().trim())));
			sourceDVO.setM_strEventDesc(Utility.trimStringValue(((String)map.get("EVENT_DESC"))));
			sourceDVO.setM_strEventLoaded(Utility.trimStringValue(((String)map.get("EVENT_LOADED"))).toUpperCase());
			sourceDVO.setM_nSourceID(count++);
			
			selectedCostEventList.add(sourceDVO);
		}
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return selectedCostEventList;
	}
	
	public List<SourceDVO> getSelectedInvestmentEventList(RequestDVO requestDVO) throws ApplicationException{
		List<SourceDVO> selectedInvestmentEventList = new ArrayList<SourceDVO>();
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		List<Map<String,Object>> results = null;
		try{
		results = getJdbcTemplateObject().queryForList(INVESTMENT_SOURCE_SELECTED_EVENTS, new Object[] {eventDVO.getM_strEventName(),eventDVO.getM_nEventRevision()});
		int count= 0;
		for(Map map : results){
			
			SourceDVO sourceDVO = new SourceDVO();

			sourceDVO.setM_nSeqNumber(Integer.valueOf((map.get("SEQ_NO").toString().trim())));
			sourceDVO.setM_strPriorEventName(Utility.trimStringValue(((String)map.get("PRIOR_EVENT_NAME"))));
			sourceDVO.setM_nPriorEventRevision(Integer.valueOf((map.get("PRIOR_EVENT_REV_NO").toString().trim())));
			sourceDVO.setM_strPriEventSTGCode(Utility.trimStringValue(((String)map.get("PRIOR_INV_STG_CODE"))));
			sourceDVO.setM_strInvSTGCode(Utility.trimStringValue(((String)map.get("INV_STAGE_CODE"))));
			sourceDVO.setM_strEventDesc(Utility.trimStringValue(((String)map.get("PH_COST_EVENT_TEXT"))));
			sourceDVO.setM_nSourceID(count++);
			
			
			selectedInvestmentEventList.add(sourceDVO);
		}
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return selectedInvestmentEventList;
	}
	
	public ResponseDVO getSourceDetails(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		HashMapDVO hmdvo = new HashMapDVO();
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		try{
		HashMap<String, Object> hmpMap = new HashMap<String, Object>();
		hmpMap.put("availableEventList", getAvailableEventList(requestDVO));
		hmpMap.put("availableCostSourceNewModelEventList", getAvailableNewModelEventList(requestDVO));//Project Id: PR03601 CART 2 Phase 2. Changes Done: Fetching Cost Source - New Model for Cost Source - New Model Tab.
		hmpMap.put("selectedPartEventList", getSelectedPartEventList(requestDVO));
		//PSCC-2586 - Enable cost source tab for budget event
		if (eventDVO.getM_strEventType().equalsIgnoreCase("BUCE")){
			hmpMap.put("selectedCostEventList", getSelectedCostEventForActToBud(requestDVO));
		}else{
			hmpMap.put("selectedCostEventList", getSelectedCostEventList(requestDVO));
		}
		//PSCC-2586 End
		hmpMap.put("selectedInvestmentEventList", getSelectedInvestmentEventList(requestDVO));
		hmpMap.put("selectedCostSourceNewModelEventList", getSelectedCostSourceNewModelEventList(requestDVO));
		
		hmdvo.setM_hmpMap(hmpMap );
		responseDVO.setM_abstractDVO(hmdvo);
	}catch(Exception exception){
		throwDatabaseException(exception);
	}
		
		
		return responseDVO;
	}
	
	public ResponseDVO deleteSelectedApplications(RequestDVO requestDVO, boolean isloaded) throws ApplicationException{
		
		String location = CLASS_NAME + ".deleteSelectedApplications()";
	 	String returnCode = null;
	 	String returnMessage = null;
	 	HashMapDVO hmapDVO = new HashMapDVO();
		HashMap hmap = new HashMap();
		ResponseDVO responseDVO = new ResponseDVO();
	 	boolean isSuccess = false;
	 	ListDVO listDVO = (ListDVO) requestDVO.getM_abstractDVO();
	 	ArrayList<RequestedApplicationDVO> arlList = (ArrayList<RequestedApplicationDVO>)listDVO.getList();
		
		try{
			/*******************************************************
			 * START - This code block needs to be uncommented during UC 6 release.
			 *******************************************************/
			
			/*******************************************************
			 * END - This code block needs to be uncommented during UC 6 release.
			 *******************************************************/
			
			if(null != arlList)
			for(RequestedApplicationDVO inDVO : arlList){
				
				/**
				 * Code block for delete MTO for early roll out sprint 1, once UC 6 is moved need to remove this block and un-comment the block above/ below.
				 */
				getJdbcTemplateObject().update(DELETE_SELECTED_APPLICATION, new Object[] {inDVO.getM_strEventName(),inDVO.getM_nRevision(),
						inDVO.getM_strPlant(),inDVO.getM_strModel(),inDVO.getM_strMTCType(), inDVO.getM_strMTCOption(),
						inDVO.getM_strPartColorCode()});
				
				
				/**
				 * Commenting this code so that SP is called for both loaded and non-loaded events  -> This block has been added above as UC 6 is not being moved.
				 * changes done to handle cross reference issue - when an MTO is deleted from ERA1, cross referenced MTOs must be released 
				 * This was earlier handled in SP FCS999P for loaded events. Changes done so that cross reference issue is handled for non-loaded events as well.
				 * loaded status is passed to SP, deletion from ERA1 table for non-loaded events will be handled from SP
				 */

			
				/*******************************************************
				 * START - This code block needs to be uncommented during UC 6 release.
				 *******************************************************/
				
				/*******************************************************
				 * END - This code block needs to be uncommented during UC 6 release.
				 *******************************************************/
				
		 	}
			 	
			isSuccess = true;
			hmap.put(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE, returnMessage);
	        hmap.put(ApplicationConstantsIF.APP_CONSTANTS.IS_SUCCESS, isSuccess);
	        hmapDVO.setM_hmpMap(hmap);
		     responseDVO.setM_abstractDVO(hmapDVO);
			
		}catch (Exception exception) {
			exception.printStackTrace();
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting " + location + " location ");
			return responseDVO;   
		
		}
	
	public ResponseDVO getEventStatusList(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		HashMapDVO hmdvo = new HashMapDVO();
		List<EventStatusDVO> arlEventStatusList = new ArrayList<EventStatusDVO>();		
		HashMap hMap = new HashMap();
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		List<Map<String,Object>> results = null;
		Object[] objSearchParams = null;
		String finalQuery = null;
		try{
		if(eventDVO.isM_bIsEventLoaded()){
			objSearchParams =  new Object[] {eventDVO.getM_strEventName(),new BigDecimal(eventDVO.getM_nEventRevision())};
			finalQuery = GET_EVENT_STATUS_DETAILS_FOR_LOADED_EVENT;
			results = getJdbcTemplateObject().queryForList(finalQuery, objSearchParams);
			for(Map map : results){
				
				EventStatusDVO statusDVO = new EventStatusDVO();
				statusDVO.setM_strActivity(Utility.trimStringValue(((String)map.get("CODE_DESC_TEXT"))));
				if(null!=map.get("PH_EVENT_ACT_TSTP")){
					statusDVO.setM_strDate(new SimpleDateFormat("MM/dd/yyyy").format(map.get("PH_EVENT_ACT_TSTP")));
				}
				
				
				arlEventStatusList.add(statusDVO);
			}
		}else{
			objSearchParams =  new Object[] {eventDVO.getM_strEventName()};
			finalQuery = GET_EVENT_STATUS_DETAILS_FOR_NOT_LOADED_EVENT;
			results = getJdbcTemplateObject().queryForList(replaceSchemaNames(finalQuery), objSearchParams);
			for(Map map : results){
				
				EventStatusDVO statusDVO = new EventStatusDVO();
				statusDVO.setM_strActivity(Utility.trimStringValue(((String)map.get("CODE_DESC_TEXT"))));
				if(null!=map.get("PH_EVENT_ACT_TSTP")){
					statusDVO.setM_strDate(Utility.trimStringValue(((String)String.format("%1$TD", map.get("PH_EVENT_ACT_TSTP")))));
				}
				statusDVO.setM_strUser(Utility.trimStringValue(((String)map.get("MAINT_LOGON_ID_NO"))));
				
				
				arlEventStatusList.add(statusDVO);
			}
		}
		hMap.put(ApplicationConstantsIF.HMAP_KEY.EVENT_STATUS_LIST,arlEventStatusList);
		HashMapDVO hashMapDVO = new HashMapDVO();
        hashMapDVO.setM_hmpMap(hMap);
        responseDVO.setM_abstractDVO(hashMapDVO);    
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
        return responseDVO;
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2:
	 * This method has been updated in order to consder Type and option as search criteria. And to fetch only frame MTOs
	 * @param requestDVO
	 * @return
	 * @throws ApplicationException
	 */
	public ResponseDVO getGetApplicationList(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		List<RequestedApplicationDVO> applicationList = new ArrayList<RequestedApplicationDVO>();
		RequestedApplicationDVO reqAppDVO = (RequestedApplicationDVO)requestDVO.getM_abstractDVO();
		List<Map<String,Object>> results = null;
		int dvoID = 0;
		String finalQuery = null;
		try{
		String strPlantTarget = Utility.formatQueryParam(reqAppDVO.getM_strPlant());
		String strModelDevCode = Utility.formatQueryParam(reqAppDVO.getM_strReqAppModel());
		String strType = Utility.formatQueryParam(reqAppDVO.getM_strType());
		String strOption = Utility.formatQueryParam(reqAppDVO.getM_strOption());
		String strModelYear = Utility.formatQueryParam(reqAppDVO.getM_strModelYear());
		String strProductCode = Utility.formatQueryParam(reqAppDVO.getM_strProduct());
		String strVehicle = Utility.formatQueryParam(reqAppDVO.getM_strVehicle());
		String strEventName = Utility.formatQueryParam(reqAppDVO.getM_strEventName());
		String strRevision = Utility.formatQueryParam(String.valueOf(reqAppDVO.getM_nRevision()));
		String strPriorEventName = Utility.formatQueryParam(reqAppDVO.getM_strPriorEvent());
		String strPriorEventRevision = Utility.formatQueryParam(String.valueOf(reqAppDVO.getM_nPriorEventRevision()));
		
		/*String FETCH_AVAILABLE_APP_LIST_2 = "  (case when '"+strModelDevCode+"' = '' then '' else MDL.TGT_MODEL_DEV_CODE end) =  "+ 
		"  (case when '"+strModelDevCode+"' = ''  then '' else '"+strModelDevCode+"' end) AND  "+
		"  (case when '"+strModelYear+"' = '' then '' else MDL.MODEL_YEAR_DATE end) =  "+ 
		"  (case when '"+strModelYear+"' = ''  then '' else '"+strModelYear+"' end) AND  "+ 
		"  (case when '"+strProductCode+"'= '' then '' else MDL.PRODUCT_GROUP_CODE end) =  "+ 
		"  (case when '"+strProductCode+"' = ''  then '' else '"+strProductCode+"' end) AND  "+ 
		"  (case when '"+strVehicle+"' = '' then '' else MDL.VEHICLE_MODEL_CODE end) =  "+ 
		"  (case when '"+strVehicle+"' = ''  then '' else '"+strVehicle+"' end) AND  "+ 
		"  ((OPT.TGT_PROTO_BEG_DATE <= '"+Utility.formatQueryParam(reqAppDVO.getM_strTGTProtoBegDate())+"' AND  "+
		"  OPT.TGT_PROTO_END_DATE >= '"+Utility.formatQueryParam(reqAppDVO.getM_strTGTProtoEndDate())+"' ) OR  "+
		"  (OPT.TGT_MASS_BEG_DATE <= '"+Utility.formatQueryParam(reqAppDVO.getM_strTGTMassBegDate())+"' AND  "+
		"  OPT.TGT_MASS_END_DATE >= '"+Utility.formatQueryParam(reqAppDVO.getM_strTGTMassEndDate())+"' )) AND "+
		"  ERA.TGT_PLANT_LOC_CODE = MDL.TGT_PLANT_LOC_CODE AND  "+
		"  ERA.TGT_MODEL_DEV_CODE = MDL.TGT_MODEL_DEV_CODE AND  "+
		"  ERA.MTC_TYPE = OPT.MTC_TYPE AND  "+
		"  ERA.MTC_OPTION = OPT.MTC_OPTION AND  "+
		"  ERA.PART_COLOR_CODE = ''  "+
		"  UNION  "+ 
		"  SELECT DISTINCT MDL.TGT_PLANT_LOC_CODE,  "+
		"  MDL.TGT_MODEL_DEV_CODE,  "+
		"  SAF.MTC_TYPE,  "+
		"  SAF.MTC_OPTION,  "+
		"  '' AS PART_COLOR_CODE  "+
		"  FROM FCERA1 ERA, TIX.TISAP4 SAF  "+
		"  INNER JOIN TIX.TIMDL1 MDL ON  "+
		"  SAF.PLANT_LOC_CODE = MDL.PLANT_LOC_CODE AND  "+
		"  SAF.MTC_MODEL = MDL.MTC_MODEL AND  "+
		"  MDL.TGT_MODEL_DEV_CODE = SAF.TGT_MODEL_DEV_CODE  "+
		"  WHERE MDL.TGT_PLANT_LOC_CODE = 'Y' AND  ";
		
		String FETCH_AVAILABLE_APP_LIST_3 = 
			"  MDL.TGT_PLANT_LOC_CODE = SAF.TGT_PLANT_LOC_CODE AND  "+
			"  (case when '"+strModelDevCode+"' = '' then '' else MDL.TGT_MODEL_DEV_CODE end) =  "+ 
			"  (case when '"+strModelDevCode+"' = ''  then '' else '"+strModelDevCode+"' end) AND  "+
			"  (case when '"+strModelYear+"' = '' then '' else MDL.MODEL_YEAR_DATE end) =  "+ 
			"  (case when '"+strModelYear+"' = ''  then '' else '"+strModelYear+"' end) AND  "+ 
			"  (case when '"+strProductCode+"' = '' then '' else MDL.PRODUCT_GROUP_CODE end) =  "+ 
			"  (case when '"+strProductCode+"' = ''  then '' else '"+strProductCode+"' end) AND  "+ 
			"  (case when '"+strVehicle+"' = '' then '' else MDL.VEHICLE_MODEL_CODE end) =  "+ 
			"  (case when '"+strVehicle+"' = ''  then '' else '"+strVehicle+"' end) AND  "+ 
			"  (SAF.EFF_BEG_DATE <= '"+Utility.formatQueryParam(reqAppDVO.getM_strTGTProtoBegDate())+"' AND  "+
			"  SAF.EFF_END_DATE >= '"+Utility.formatQueryParam(reqAppDVO.getM_strTGTProtoEndDate())+"') AND  "+
			"  ERA.TGT_PLANT_LOC_CODE = MDL.TGT_PLANT_LOC_CODE AND  "+
			"  ERA.TGT_MODEL_DEV_CODE = MDL.TGT_MODEL_DEV_CODE AND  "+
			"  ERA.MTC_TYPE = SAF.MTC_TYPE AND  "+
			"  ERA.MTC_OPTION = SAF.MTC_OPTION AND  "+
			"  ERA.PART_COLOR_CODE = ''  ";
		String FETCH_AVAILABLE_APP_LIST_WHR_CLAUSE = "  ERA.PH_COST_EVENT_NAME = '"+Utility.formatQueryParam(reqAppDVO.getM_strPriorEvent())+"' AND  " +
				"  ERA.EVENT_REV_NO = '"+Utility.formatQueryParam(reqAppDVO.getM_strPriorEvent())+"' AND ";*/
		if(null!= strPriorEventName && !ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE.equals(strPriorEventName)){
			String modelWhereClause1 = TGT_MODEL_DEV_CODE_WHR_CLAUSE2.replace("?",null!= strModelDevCode && !ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE.equals(strModelDevCode)? "'"+strModelDevCode+"'" : "ERA.TGT_MODEL_DEV_CODE");
			String modelWhereClause2 = TGT_MODEL_DEV_CODE_WHR_CLAUSE3.replace("?",null!= strModelDevCode && !ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE.equals(strModelDevCode)? "'"+strModelDevCode+"'" : "ERA.TGT_MODEL_DEV_CODE");
			String modelWhereClause3 = TGT_MODEL_DEV_CODE_WHR_CLAUSE4.replace("?",null!= strPlantTarget && !ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE.equals(strPlantTarget)? "'"+strPlantTarget+"'" : "ERA.TGT_PLANT_LOC_CODE");
			String modelWhereClause4 = TGT_MODEL_DEV_CODE_WHR_CLAUSE5.replace("?",null!= strPlantTarget && !ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE.equals(strPlantTarget)? "'"+strPlantTarget+"'" : "ERA.TGT_PLANT_LOC_CODE");
			String modelWhereClause5 = MODEL_TYPE_WHR_CLAUSE1.replace("?",null!= strType && !ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE.equals(strType)? "'"+strType+"'" : "ERA.MTC_TYPE");
			String modelWhereClause6 = MODEL_TYPE_WHR_CLAUSE2.replace("?",null!= strType && !ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE.equals(strType)? "'"+strType+"'" : "ERA.MTC_TYPE");
			String queryForPriorEvent = " SELECT DISTINCT ERA.TGT_PLANT_LOC_CODE, " +
			" ERA.TGT_MODEL_DEV_CODE, " +
			" ERA.MTC_TYPE, " +
			" ERA.MTC_OPTION, " +
			" ' ' AS PART_COLOR_CODE " +
			" FROM FCERA1 ERA " +
			" WHERE ERA.PH_COST_EVENT_NAME = '"+strPriorEventName+"' AND " +
			" ERA.EVENT_REV_NO = '"+strPriorEventRevision+"' AND " +
			modelWhereClause3 + modelWhereClause1 + modelWhereClause5 +
			" ERA.MTC_OPTION =  ERA.MTC_OPTION  AND " +
			" ERA.MTC_TYPE =  ERA.MTC_TYPE  AND " +
			" NOT EXISTS ( " +
			" SELECT '1'  " +
			" FROM FCERA1 ER2 " +
			" WHERE ER2.PH_COST_EVENT_NAME = '"+strEventName+"' AND " +
			" ER2.EVENT_REV_NO = '"+strRevision+"' AND " +
			modelWhereClause4 + modelWhereClause2 + modelWhereClause6 +
			" ER2.MTC_TYPE = ERA.MTC_TYPE AND " +
			" ER2.MTC_OPTION = ERA.MTC_OPTION AND " +
			" ER2.PART_COLOR_CODE = '' " +
			" ) " +
			" ORDER BY ERA.TGT_PLANT_LOC_CODE, " +
			" ERA.TGT_MODEL_DEV_CODE, " +
			" ERA.MTC_TYPE, " +
			" ERA.MTC_OPTION";
			finalQuery = queryForPriorEvent;
		}else{
			String modelWhereClause = TGT_MODEL_DEV_CODE_WHR_CLAUSE.replace("?",null!= strModelDevCode && !ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE.equals(strModelDevCode)? "'"+strModelDevCode+"'" : "MDL.TGT_MODEL_DEV_CODE");
			String typeWhereClause = MODEL_TYPE_WHR_CLAUSE.replace("?",null!= strType && !ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE.equals(strType)? "'"+strType+"'" : "OPT.MTC_TYPE");
			String optionWhereClause = MODEL_OPTION_WHR_CLAUSE.replace("?",null!= strOption && !ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE.equals(strOption)? "'"+strOption+"'" : "OPT.MTC_OPTION");
			String typeSAFWhereClause = MODEL_TYPE_SAF_WHR_CLAUSE.replace("?",null!= strType && !ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE.equals(strType)? "'"+strType+"'" : "SAF.MTC_TYPE");
			String optionSAFWhereClause = MODEL_OPTION_SAF_WHR_CLAUSE.replace("?",null!= strOption && !ApplicationConstantsIF.APP_CONSTANTS.DEFAULT_SELECT_OPTION_VALUE.equals(strOption)? "'"+strOption+"'" : "SAF.MTC_OPTION");
			String FETCH_AVAILABLE_APP_LIST_11 =" SELECT DISTINCT MDL.TGT_PLANT_LOC_CODE, " +
			" MDL.TGT_MODEL_DEV_CODE, " +
			" OPT.MTC_TYPE, " +
			" OPT.MTC_OPTION, " +
			" '' AS PART_COLOR_CODE " +
			" FROM --TIX_SCHEMA--.TIOPT1 OPT " +
			" INNER JOIN --TIX_SCHEMA--.TIMDL1 MDL ON " +
			" OPT.PLANT_LOC_CODE = MDL.PLANT_LOC_CODE AND " +
			" OPT.MTC_MODEL = MDL.MTC_MODEL  " +
			" WHERE MDL.TGT_PLANT_LOC_CODE <> 'Y' AND ";

			String FETCH_AVAILABLE_APP_LIST_12 = " MDL.MODEL_YEAR_DATE = '"+strModelYear+"' AND " +
			" MDL.PRODUCT_GROUP_CODE= '"+strProductCode+"' AND " +
			" MDL.VEHICLE_MODEL_CODE =  '"+strVehicle+"' AND " +
			"  ((OPT.TGT_PROTO_BEG_DATE <= '"+Utility.formatQueryParam(reqAppDVO.getM_strTGTProtoBegDate())+"' AND  "+
			"  OPT.TGT_PROTO_END_DATE >= '"+Utility.formatQueryParam(reqAppDVO.getM_strTGTProtoEndDate())+"' ) OR  "+
			"  (OPT.TGT_MASS_BEG_DATE <= '"+Utility.formatQueryParam(reqAppDVO.getM_strTGTMassBegDate())+"' AND  "+
			"  OPT.TGT_MASS_END_DATE >= '"+Utility.formatQueryParam(reqAppDVO.getM_strTGTMassEndDate())+"' )) AND "+
			" NOT EXISTS ( " +
			" SELECT '1' " + 
			" FROM FCERA1 ERA " +
			" WHERE ERA.PH_COST_EVENT_NAME = '"+strEventName+"' AND " +
			" ERA.EVENT_REV_NO = '"+strRevision+"' AND " +
			" ERA.TGT_PLANT_LOC_CODE = MDL.TGT_PLANT_LOC_CODE AND " +
			" ERA.TGT_MODEL_DEV_CODE = MDL.TGT_MODEL_DEV_CODE AND " +
			" ERA.MTC_TYPE = OPT.MTC_TYPE AND " +
			" ERA.MTC_OPTION = OPT.MTC_OPTION AND " +
			" ERA.PART_COLOR_CODE = '' " +
			" ) " +
			" UNION " + 
			" SELECT DISTINCT MDL.TGT_PLANT_LOC_CODE, " +
			" MDL.TGT_MODEL_DEV_CODE, " +
			" SAF.MTC_TYPE, " +
			" SAF.MTC_OPTION, " +
			" '' AS PART_COLOR_CODE " +
			" FROM --TIX_SCHEMA--.TISAP4 SAF " +
			" INNER JOIN --TIX_SCHEMA--.TIMDL1 MDL ON " +
			" SAF.PLANT_LOC_CODE = MDL.PLANT_LOC_CODE AND " +
			" SAF.MTC_MODEL = MDL.MTC_MODEL AND " +
			" MDL.TGT_MODEL_DEV_CODE = SAF.TGT_MODEL_DEV_CODE " +
			" WHERE MDL.TGT_PLANT_LOC_CODE = 'Y' AND " +
			" MDL.TGT_PLANT_LOC_CODE = SAF.TGT_PLANT_LOC_CODE AND ";

			String FETCH_AVAILABLE_APP_LIST_13 =" MDL.MODEL_YEAR_DATE = '"+strModelYear+"' AND " +
			" MDL.PRODUCT_GROUP_CODE= '"+strProductCode+"' AND " +
			" MDL.VEHICLE_MODEL_CODE = '"+strVehicle+"' AND " +
			"  (SAF.EFF_BEG_DATE <= '"+Utility.formatQueryParam(reqAppDVO.getM_strTGTProtoBegDate())+"' AND  "+
			"  SAF.EFF_END_DATE >= '"+Utility.formatQueryParam(reqAppDVO.getM_strTGTProtoEndDate())+"') AND  "+
			" NOT EXISTS ( " +
			" SELECT '1'  " +
			" FROM FCERA1 ERA " +
			" WHERE ERA.PH_COST_EVENT_NAME = '"+strEventName+"' AND " +
			" ERA.EVENT_REV_NO = '"+strRevision+"' AND " +
			" ERA.TGT_PLANT_LOC_CODE = MDL.TGT_PLANT_LOC_CODE AND " +
			" ERA.TGT_MODEL_DEV_CODE = MDL.TGT_MODEL_DEV_CODE AND " +
			" ERA.MTC_TYPE = SAF.MTC_TYPE AND " +
			" ERA.MTC_OPTION = SAF.MTC_OPTION AND " +
			" ERA.PART_COLOR_CODE = '' " +
			" )  ";
			
			finalQuery = FETCH_AVAILABLE_APP_LIST_11+modelWhereClause+typeWhereClause+optionWhereClause+FETCH_AVAILABLE_APP_LIST_12
							+modelWhereClause+typeSAFWhereClause+optionSAFWhereClause+FETCH_AVAILABLE_APP_LIST_13;
			
		}
		
		//Query merged with finalQuery in order to fetch Frame MTOs only.
		String queryToFetchFrameMTOs = " SELECT mtoTable.TGT_PLANT_LOC_CODE, mtoTable.TGT_MODEL_DEV_CODE , mtoTable.MTC_TYPE, mtoTable.MTC_OPTION, ' ' AS PART_COLOR_CODE" +
									   " FROM ( "+finalQuery+
									   " ) mtoTable WHERE mtoTable.TGT_MODEL_DEV_CODE IN" +
									   " ( SELECT TIP.TGT_MODEL_DEV_CODE FROM --TIX_SCHEMA--.TIPMM1 TIP WHERE ENG_FRAME_MDL_CODE =2 GROUP BY TIP.TGT_MODEL_DEV_CODE)";
		
		results = getJdbcTemplateObject().queryForList(replaceSchemaNames(queryToFetchFrameMTOs), new Object[] {});
		for(Map map : results){
			
			RequestedApplicationDVO requestedApplicationDVO = new RequestedApplicationDVO();
			
			
			requestedApplicationDVO.setM_nDVOId(dvoID++);
			requestedApplicationDVO.setM_strEventName(strEventName);
			requestedApplicationDVO.setM_nRevision(reqAppDVO.getM_nRevision());
			requestedApplicationDVO.setM_strPlant(Utility.trimStringValue(((String)map.get("TGT_PLANT_LOC_CODE"))));
			requestedApplicationDVO.setM_strModel(Utility.trimStringValue(((String)map.get("TGT_MODEL_DEV_CODE"))));
			requestedApplicationDVO.setM_strMTCType(Utility.trimStringValue(((String)map.get("MTC_TYPE"))));
			requestedApplicationDVO.setM_strMTCOption(Utility.trimStringValue(((String)map.get("MTC_OPTION"))));
			requestedApplicationDVO.setM_strPartColorCode(Utility.trimStringValue(((String)map.get("PART_COLOR_CODE"))));
			
			
			applicationList.add(requestedApplicationDVO);
		}
		
		ListDVO listDVO = new ListDVO();
		listDVO.setList(applicationList);
		
		responseDVO.setM_abstractDVO(listDVO);
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return responseDVO;
		
	}
	
	/**
	 * @description: This method assigns the security code to the list of items frozen for this event
	 * @param requestDVO
	 * @return boolean
	 */
	public boolean addDataEntryDetails(RequestDVO requestDVO) throws ApplicationException{
		boolean isSuccess = false;
		int result = 0;
		Object[] paramArray = null;
		try{
		eventDVO = (EventDVO) requestDVO.getM_abstractDVO();
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		if(null != requestDVO.getM_userInfoDVO())
			userInfoDVO = requestDVO.getM_userInfoDVO();
		paramArray = new Object[]{eventDVO.getM_strEventName() , eventDVO.getM_nEventRevision(),
						eventDVO.getDataEntry().getM_strKey() , userInfoDVO.getM_strUserLogonId() , "FCEEMD2U"};

		result = getJdbcTemplateObject().update(EventCreationSQLIF.ADD_DATA_ENTRY_FREEZE , paramArray);
		if(result > 0){
			isSuccess = true;
		}
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return isSuccess;
	}
	public boolean deleteDataEntryDetails(RequestDVO requestDVO) throws ApplicationException{
		boolean isSuccess = false;
		int result = 0;
		Object[] paramArray = null;
		try{
		eventDVO = (EventDVO) requestDVO.getM_abstractDVO();
		
		paramArray = new Object[]{eventDVO.getM_strEventName(), eventDVO.getM_nEventRevision(), eventDVO.getDataEntry().getM_strKey()};
			
		result = getJdbcTemplateObject().update(EventCreationSQLIF.DELETE_DATA_ENTRY_FREEZE , paramArray);
		if(result > 0){
			isSuccess = true;
		}
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return isSuccess;
	}
	public ResponseDVO getFrameEngineMissionList(RequestDVO requestDVO)  throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		ListDVO listDVO = new ListDVO();
		List<FrameEngineMissionDVO> arlFEMList = new ArrayList<FrameEngineMissionDVO>();
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		List<Map<String,Object>> results = null;
		try{
		results = getJdbcTemplateObject().queryForList(GET_FEM_DETAILS, new Object[] {eventDVO.getM_strEventName(),eventDVO.getM_nEventRevision()});
		FrameEngineMissionDVO objFEMDVO = null;
		MTODVO mtoDVO = null;
		for(Map map : results){
			objFEMDVO = new FrameEngineMissionDVO();
			objFEMDVO.setM_strEventName(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_NAME))));
			objFEMDVO.setM_intRevisionNo(((BigDecimal)map.get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_REV_NO_COLUMN)).intValue());
			mtoDVO = new MTODVO();
			mtoDVO.setM_strPlant(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.TGT_PLANT_LOC_CODE_COLUMN))));
			mtoDVO.setM_strModel(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.TGT_MODEL_DEV_CODE_COLUMN))));
			mtoDVO.setM_strType(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.MTC_TYPE_COLUMN))));
			mtoDVO.setM_strOption(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.MTC_OPTION_COLUMN))));
			objFEMDVO.setM_FrameMTO(mtoDVO);
			mtoDVO = new MTODVO();
			mtoDVO.setM_strPlant(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.TGT_ENG_PLANT_CODE_COLUMN))));
			mtoDVO.setM_strModel(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.TGT_ENG_FR_MOD_CDE_COLUMN))));
			mtoDVO.setM_strType(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.TGT_ENG_FR_TY_CODE_COLUMN))));
			mtoDVO.setM_strOption(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.TGT_ENGFR_OPT_CODE_COLUMN))));
			objFEMDVO.setM_EngineMTO(mtoDVO);
			mtoDVO = new MTODVO();
			mtoDVO.setM_strPlant(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.TGT_MIS_PLANT_CODE_COLUMN))));
			mtoDVO.setM_strModel(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.TGT_MIS_FR_MOD_CDE_COLUMN))));
			mtoDVO.setM_strType(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.TGT_MIS_FR_TY_CODE_COLUMN))));
			mtoDVO.setM_strOption(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.TGT_MISFR_OPT_CODE_COLUMN))));
			objFEMDVO.setM_MissionMTO(mtoDVO);
			arlFEMList.add(objFEMDVO);
		}
		
		listDVO.setList(arlFEMList);
		responseDVO.setM_abstractDVO(listDVO);
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return responseDVO;
	}
	
	public ResponseDVO getExchangeRatesList(RequestDVO requestDVO)  throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		ListDVO listDVO = new ListDVO();
		List<ExchangeRateDVO> exchngRateList = new ArrayList<ExchangeRateDVO>();
		eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		List<Map<String,Object>> results = null;
		ExchangeRateDVO exchngRateDVO = null;
		try{
		results = getJdbcTemplateObject().queryForList(GET_EXCHANGE_RATES, new Object[] {eventDVO.getM_strEventName(),eventDVO.getM_nEventRevision()});
		for(Map map : results){
			exchngRateDVO = new ExchangeRateDVO();
			exchngRateDVO.setM_strEventName(eventDVO.getM_strEventName());
			exchngRateDVO.setM_intEventRevNo(eventDVO.getM_nEventRevision());
			exchngRateDVO.setM_strFromCurrency(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.FROM_ISO_CUR_CODE_COLUMN))));
			exchngRateDVO.setM_strToCurrency(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.TO_ISO_CUR_CODE_COLUMN))));
			exchngRateDVO.setM_strExchangeRate(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(map.get(ApplicationConstantsIF.APP_CONSTANTS.EXCHANGE_RATE_AMT_COLUMN)));
			
			exchngRateList.add(exchngRateDVO);
		}
		listDVO.setList(exchngRateList);
		responseDVO.setM_abstractDVO(listDVO);
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return responseDVO;
	}
	
	public ResponseDVO getEventSecurityList(RequestDVO requestDVO)  throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		HashMapDVO hmdvo = new HashMapDVO();
		HashMap<String, Object> hmpMap = new HashMap<String, Object>();
		List<KeyValuePairDVO> frozenList = new ArrayList<KeyValuePairDVO>();
		List<KeyValuePairDVO> unFrozenList = new ArrayList<KeyValuePairDVO>();
		eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		List<Map<String,Object>> results = null;
		try{
		results = getJdbcTemplateObject().queryForList(GET_UNFROZEN_DATA_ENTRY_LIST, new Object[] {eventDVO.getM_strEventName(),eventDVO.getM_nEventRevision()});
		KeyValuePairDVO keyValObj = null;
		for(Map map : results){
			keyValObj = new KeyValuePairDVO();
			keyValObj.setM_strKey(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.CODE_COLUMN))));
			keyValObj.setM_objValue(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.CODE_DESC_TEXT_COLUMN))));
			unFrozenList.add(keyValObj);
		}
		
		results = getJdbcTemplateObject().queryForList(GET_FROZEN_DATA_ENTRY_LIST, new Object[] {eventDVO.getM_strEventName(),eventDVO.getM_nEventRevision()});
		for(Map map : results){
			keyValObj = new KeyValuePairDVO();
			keyValObj.setM_strKey(Utility.trimStringValue(((String)map.get("UPD_ACTIVITY_CODE"))));
			keyValObj.setM_objValue(Utility.trimStringValue(((String)map.get(ApplicationConstantsIF.APP_CONSTANTS.CODE_DESC_TEXT_COLUMN))));
			frozenList.add(keyValObj);
		}
		hmpMap.put(ApplicationConstantsIF.HMAP_KEY.UNFROZEN_DATA_ENTRY_LIST, unFrozenList);
		hmpMap.put(ApplicationConstantsIF.HMAP_KEY.FROZEN_DATA_ENTRY_LIST, frozenList);
		hmdvo.setM_hmpMap(hmpMap);
		responseDVO.setM_abstractDVO(hmdvo);
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return responseDVO;
	}
	
	public boolean addExchangeRate(RequestDVO requestDVO) throws ApplicationException{
		boolean isSuccess = false;
		int result = 0;
		ExchangeRateDVO exchngDVO = new ExchangeRateDVO();
		HashMapDVO hmapDVO = new HashMapDVO();
		hmapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
		try{
		exchngDVO = (ExchangeRateDVO) hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.EXCHANGE_RATE_DETAILS);
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		if(null != requestDVO.getM_userInfoDVO())
			userInfoDVO = requestDVO.getM_userInfoDVO();
		result = getJdbcTemplateObject().update(EventCreationSQLIF.ADD_EXCHANGE_RATE 
				, new Object[]{exchngDVO.getM_strEventName(), new BigDecimal(exchngDVO.getM_intEventRevNo())
				, exchngDVO.getM_strFromCurrency(), exchngDVO.getM_strToCurrency() , new BigDecimal(exchngDVO.getM_strExchangeRate()), userInfoDVO.getM_strUserLogonId() });
		if(result > 0)
			isSuccess = true;
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return isSuccess;
	}
	
	public boolean updateExchangeRate(RequestDVO requestDVO) throws ApplicationException{
		boolean isSuccess = false;
		int result = 0;
		ExchangeRateDVO exchngDVO = new ExchangeRateDVO();
		HashMapDVO hmapDVO = new HashMapDVO();
		hmapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		
		try{
		exchngDVO = (ExchangeRateDVO) hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.EXCHANGE_RATE_DETAILS);
		if(null != requestDVO.getM_userInfoDVO())
			userInfoDVO = requestDVO.getM_userInfoDVO();
		result = getJdbcTemplateObject().update(EventCreationSQLIF.UPDATE_EXCHANGE_RATE 
				, new Object[]{new BigDecimal(exchngDVO.getM_strExchangeRate()) , userInfoDVO.getM_strUserLogonId() 
				, exchngDVO.getM_strEventName(), new BigDecimal(exchngDVO.getM_intEventRevNo())
				, exchngDVO.getM_strFromCurrency(), exchngDVO.getM_strToCurrency()});
		if(result > 0)
			isSuccess = true;
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return isSuccess;
	}
	
	public boolean deleteFrameEnginMissionLink(RequestDVO requestDVO) throws ApplicationException{
		boolean isSuccess = false;
		int result = 0;
		FrameEngineMissionDVO frmEngMisDVO = new FrameEngineMissionDVO();
		frmEngMisDVO = (FrameEngineMissionDVO) requestDVO.getM_abstractDVO();
		try{
		result = getJdbcTemplateObject().update(EventCreationSQLIF.DELETE_FRAME_ENGINE_MISSION_LINK 
				, new Object[]{frmEngMisDVO.getM_strEventName() , new BigDecimal(frmEngMisDVO.getM_intRevisionNo())
				, frmEngMisDVO.getM_FrameMTO().getM_strPlant() , frmEngMisDVO.getM_FrameMTO().getM_strModel() , frmEngMisDVO.getM_FrameMTO().getM_strType() , frmEngMisDVO.getM_FrameMTO().getM_strOption()
				, frmEngMisDVO.getM_EngineMTO().getM_strPlant() , frmEngMisDVO.getM_EngineMTO().getM_strModel() , frmEngMisDVO.getM_EngineMTO().getM_strType() , frmEngMisDVO.getM_EngineMTO().getM_strOption()
				, frmEngMisDVO.getM_MissionMTO().getM_strPlant() , frmEngMisDVO.getM_MissionMTO().getM_strModel() , frmEngMisDVO.getM_MissionMTO().getM_strType() , frmEngMisDVO.getM_MissionMTO().getM_strOption()});
		if(result > 0)
			isSuccess = true;
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return isSuccess;
	}
	public boolean addFEMLink(RequestDVO requestDVO) throws ApplicationException{
		boolean isSuccess = false;
		int result = 0;
		FrameEngineMissionDVO femDVO = new FrameEngineMissionDVO();
		HashMapDVO hmapDVO = new HashMapDVO();
		hmapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		try{
		femDVO = (FrameEngineMissionDVO) hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.NEW_FEM_LINK_DETAILS);
		if(null != requestDVO.getM_userInfoDVO())
			userInfoDVO = requestDVO.getM_userInfoDVO();
		result = getJdbcTemplateObject().update(EventCreationSQLIF.ADD_FEM_LINK 
				, new Object[]{femDVO.getM_strEventName() , new BigDecimal(femDVO.getM_intRevisionNo())
				, Utility.formatQueryParam(femDVO.getM_FrameMTO().getM_strPlant()) , Utility.formatQueryParam(femDVO.getM_FrameMTO().getM_strModel()) , Utility.formatQueryParam(femDVO.getM_FrameMTO().getM_strType()) , Utility.formatQueryParam(femDVO.getM_FrameMTO().getM_strOption())
				, Utility.formatQueryParam(femDVO.getM_EngineMTO().getM_strPlant()) , Utility.formatQueryParam(femDVO.getM_EngineMTO().getM_strModel()) , Utility.formatQueryParam(femDVO.getM_EngineMTO().getM_strType()) , Utility.formatQueryParam(femDVO.getM_EngineMTO().getM_strOption())
				, Utility.formatQueryParam(femDVO.getM_MissionMTO().getM_strPlant()) , Utility.formatQueryParam(femDVO.getM_MissionMTO().getM_strModel()) , Utility.formatQueryParam(femDVO.getM_MissionMTO().getM_strType()) , Utility.formatQueryParam(femDVO.getM_MissionMTO().getM_strOption())
				, userInfoDVO.getM_strUserLogonId()});
		if(result > 0)
			isSuccess = true;
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return isSuccess;
	}
	public boolean updateFEMLink(RequestDVO requestDVO) throws ApplicationException{
		boolean isSuccess = false;
		int result = 0;
		FrameEngineMissionDVO newFEMDVO = new FrameEngineMissionDVO();
		FrameEngineMissionDVO oldFEMDVO = new FrameEngineMissionDVO();
		HashMapDVO hmapDVO = new HashMapDVO();
		hmapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		try{
		newFEMDVO = (FrameEngineMissionDVO) hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.NEW_FEM_LINK_DETAILS);
		oldFEMDVO = (FrameEngineMissionDVO) hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.OLD_FEM_LINK_DETAILS);
		if(null != requestDVO.getM_userInfoDVO())
			userInfoDVO = requestDVO.getM_userInfoDVO();
		result = getJdbcTemplateObject().update(EventCreationSQLIF.UPDATE_FEM_LINK 
				, new Object[]{ newFEMDVO.getM_FrameMTO().getM_strPlant() , newFEMDVO.getM_FrameMTO().getM_strModel() , newFEMDVO.getM_FrameMTO().getM_strType() , newFEMDVO.getM_FrameMTO().getM_strOption()
				, newFEMDVO.getM_EngineMTO().getM_strPlant() , newFEMDVO.getM_EngineMTO().getM_strModel() , newFEMDVO.getM_EngineMTO().getM_strType() , newFEMDVO.getM_EngineMTO().getM_strOption()
				, newFEMDVO.getM_MissionMTO().getM_strPlant() , newFEMDVO.getM_MissionMTO().getM_strModel() , newFEMDVO.getM_MissionMTO().getM_strType() , newFEMDVO.getM_MissionMTO().getM_strOption()
				, userInfoDVO.getM_strUserLogonId()
				, oldFEMDVO.getM_strEventName() , new BigDecimal(oldFEMDVO.getM_intRevisionNo()) 
				, oldFEMDVO.getM_FrameMTO().getM_strPlant() , oldFEMDVO.getM_FrameMTO().getM_strModel() , oldFEMDVO.getM_FrameMTO().getM_strType() , oldFEMDVO.getM_FrameMTO().getM_strOption()
				, oldFEMDVO.getM_EngineMTO().getM_strPlant() , oldFEMDVO.getM_EngineMTO().getM_strModel() , oldFEMDVO.getM_EngineMTO().getM_strType() , oldFEMDVO.getM_EngineMTO().getM_strOption()
				, oldFEMDVO.getM_MissionMTO().getM_strPlant() , oldFEMDVO.getM_MissionMTO().getM_strModel() , oldFEMDVO.getM_MissionMTO().getM_strType() , oldFEMDVO.getM_MissionMTO().getM_strOption()});
		if(result > 0)
			isSuccess = true;
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return isSuccess;
	}
	
	
	
	public boolean addSource(RequestDVO requestDVO) throws ApplicationException{
		SourceDVO sourceDVO = (SourceDVO)requestDVO.getM_abstractDVO();
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		List<Map<String,Object>> results = null;
		boolean b_RecordAlreadyExist = false;
		try{
			if(null != requestDVO.getM_userInfoDVO())
				userInfoDVO = requestDVO.getM_userInfoDVO();
			//Check if source already exists if so do not add
			results = getJdbcTemplateObject().queryForList(CHECK_SOURCE_EXIST,new Object[]{sourceDVO.getM_strEventName(), sourceDVO.getM_nEventRevision() 
					, sourceDVO.getM_strPriorEventName(), sourceDVO.getM_nPriorEventRevision()
					, sourceDVO.getM_strEventSourceCode(), sourceDVO.getM_nSeqNumber()});
			
			if(results==null || results.size()==0){
				getJdbcTemplateObject().update(ADD_NEW_SOURCE,new Object[]{sourceDVO.getM_strEventName(), sourceDVO.getM_nEventRevision(),
						sourceDVO.getM_strEventSourceCode(), sourceDVO.getM_nSeqNumber(), sourceDVO.getM_strPriorEventName(),
						sourceDVO.getM_nPriorEventRevision(),sourceDVO.getM_strPriorCostCatCode(), userInfoDVO.getM_strUserLogonId()});
			} else {
				b_RecordAlreadyExist = true;
			}
		}catch (Exception exception) {
			throwDatabaseException(exception);
		}
		return b_RecordAlreadyExist;
	}
	
	public boolean addCostSourceBudgetEvent(RequestDVO requestDVO) throws ApplicationException{
		SourceDVO sourceDVO = (SourceDVO)requestDVO.getM_abstractDVO();
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		List<Map<String,Object>> results = null;
		boolean b_RecordAlreadyExist = false;
		try{
			if(null != requestDVO.getM_userInfoDVO())
				userInfoDVO = requestDVO.getM_userInfoDVO();
			//Check if source already exists if so do not add
			results = getJdbcTemplateObject().queryForList(CHECK_SOURCE_EXIST_LOAD_ACTUAL_TO_BUDGET,new Object[]{sourceDVO.getM_strEventName(), sourceDVO.getM_nEventRevision() 
					, sourceDVO.getM_strPriorEventName(), sourceDVO.getM_nPriorEventRevision()
					, sourceDVO.getM_nSeqNumber()});
			
			if(results==null || results.size()==0){
				getJdbcTemplateObject().update(ADD_NEW_COST_SOURCE_BUDGET,new Object[]{sourceDVO.getM_strEventName(), sourceDVO.getM_nEventRevision(),
						sourceDVO.getM_nSeqNumber(), sourceDVO.getM_strPriorEventName(),
						sourceDVO.getM_nPriorEventRevision(),sourceDVO.getM_strPriorCostCatCode(), userInfoDVO.getM_strUserLogonId()});
			} else {
				b_RecordAlreadyExist = true;
			}
		}catch (Exception exception) {
			throwDatabaseException(exception);
		}
		return b_RecordAlreadyExist;
	}
	
	public void deleteSource(RequestDVO requestDVO) throws ApplicationException{
		SourceDVO sourceDVO = (SourceDVO)requestDVO.getM_abstractDVO();
		try{
			if(null != sourceDVO.getM_strEventType() && sourceDVO.getM_strEventType().equals("BUCE")){
				getJdbcTemplateObject().update(DELETE_SOURCE_ACTUAL_TO_BUDGET,new Object[]{sourceDVO.getM_strEventName(), sourceDVO.getM_nEventRevision(),
						sourceDVO.getM_strPriorEventName(), sourceDVO.getM_nPriorEventRevision(),
						sourceDVO.getM_strEventSourceCode(), sourceDVO.getM_nSeqNumber()});
			}else{
				getJdbcTemplateObject().update(DELETE_SOURCE,new Object[]{sourceDVO.getM_strEventName(), sourceDVO.getM_nEventRevision(),
					sourceDVO.getM_strEventSourceCode(), sourceDVO.getM_nSeqNumber()});
			}
		}catch (Exception exception) {
			throwDatabaseException(exception);
		}
		
	}
	
	public void deleteCostSourceNewModel(RequestDVO requestDVO) throws ApplicationException{
		SourceDVO sourceDVO = (SourceDVO)requestDVO.getM_abstractDVO();
		try{
			getJdbcTemplateObject().update(DELETE_SOURCE+" AND PRIOR_EVENT_NAME = ? AND PRIOR_EVENT_REV_NO = ? ",new Object[]{sourceDVO.getM_strEventName(), sourceDVO.getM_nEventRevision(),
					sourceDVO.getM_strEventSourceCode(), sourceDVO.getM_nSeqNumber(), sourceDVO.getM_strPriorEventName(), sourceDVO.getM_nPriorEventRevision()});
		}catch (Exception exception) {
			throwDatabaseException(exception);
		}
		
	}
	
	public ResponseDVO getHighestRevision(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		List<Map<String,Object>> results = null;
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		try{
		results = getJdbcTemplateObject().queryForList(GET_HIGHEST_REVISION, new Object[] {eventDVO.getM_strEventName()});
		BigDecimal bdMaxRevision = null;
		for(Map map : results){
			
			bdMaxRevision = (BigDecimal)map.get("MAX_REVISION");
			
		}
		HashMapDVO hmdvo = new HashMapDVO();
		
		
		HashMap<String, Object> hmpMap = new HashMap<String, Object>();
		hmpMap.put(ApplicationConstantsIF.HMAP_KEY.MAX_REVISION, bdMaxRevision);
		hmdvo.setM_hmpMap(hmpMap );
		responseDVO.setM_abstractDVO(hmdvo);
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return responseDVO;
	}
	
	public void addEditApplicationDetails(RequestDVO requestDVO) throws ApplicationException{
		HashMap hmpUpdateEventMap = new HashMap();
        HashMapDVO hmpMapDVO = (HashMapDVO)requestDVO.getM_abstractDVO();
        hmpUpdateEventMap  = hmpMapDVO.getM_hmpMap();
        RequestedApplicationDVO requestedApplicationDVOForUpdate = (RequestedApplicationDVO)hmpUpdateEventMap.get(ApplicationConstantsIF.HMAP_KEY.REQ_APP_DVO_FOR_UPDATE);
        RequestedApplicationDVO requestedApplicationDVOOriginal = (RequestedApplicationDVO)hmpUpdateEventMap.get(ApplicationConstantsIF.HMAP_KEY.REQ_APP_DVO_ORIGINAL);
        Boolean isEventLoaded = (Boolean) hmpUpdateEventMap.get(ApplicationConstantsIF.HMAP_KEY.REQ_APP_DVO_ISEVENTLOADED);
        String srtAddUpdateFlag = (String)hmpUpdateEventMap.get(ApplicationConstantsIF.HMAP_KEY.ADD_UPDATE_DELETE_FLAG);
        String returnCode = null;
	 	String returnMessage = null;
	 	boolean isSuccess = false;
        Object[] queryObject =null;
        String srtQuery = null;
        UserInfoDVO userInfoDVO = new UserInfoDVO();
        if(null != requestDVO.getM_userInfoDVO())
			userInfoDVO = requestDVO.getM_userInfoDVO();
        if(ApplicationConstantsIF.APP_CONSTANTS.UPDATE_FLAG.equals(srtAddUpdateFlag)){
        	srtQuery = UPDATE_APPLICATION_DETAILS;
	        queryObject = new Object[]{Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strPlant()),
					Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strModel()), 
					Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strMTCType()),
					Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strMTCOption()),
					Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strPartColorCode()),
					userInfoDVO.getM_strUserLogonId(),
					requestedApplicationDVOForUpdate.getM_strEventName(),
					new BigDecimal(requestedApplicationDVOForUpdate.getM_nRevision()),
					Utility.formatQueryParam(requestedApplicationDVOOriginal.getM_strPlant()),
					Utility.formatQueryParam(requestedApplicationDVOOriginal.getM_strModel()),
					Utility.formatQueryParam(requestedApplicationDVOOriginal.getM_strMTCType()),
					Utility.formatQueryParam(requestedApplicationDVOOriginal.getM_strMTCOption()),
					Utility.formatQueryParam(requestedApplicationDVOOriginal.getM_strPartColorCode())}; 
        }else if(ApplicationConstantsIF.APP_CONSTANTS.ADD_FLAG.equals(srtAddUpdateFlag)){
        	srtQuery = INSERT_APPLICATION_DETAILS;
        	queryObject = new Object[]{requestedApplicationDVOForUpdate.getM_strEventName(),
        			new BigDecimal(requestedApplicationDVOForUpdate.getM_nRevision()),
        			Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strPlant()),
    				Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strModel()), 
    				Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strMTCType()),
    				Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strMTCOption()),
    				Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strPartColorCode()),
    				ApplicationConstantsIF.APP_CONSTANTS.BLANK_STRING,
    				ApplicationConstantsIF.APP_CONSTANTS.BLANK_STRING,
    				ApplicationConstantsIF.APP_CONSTANTS.BLANK_STRING,
    				ApplicationConstantsIF.APP_CONSTANTS.BLANK_STRING,
    				ApplicationConstantsIF.APP_CONSTANTS.BLANK_STRING,
    				userInfoDVO.getM_strUserLogonId(),"FCERAD2A"}; 
        }else if(ApplicationConstantsIF.APP_CONSTANTS.DELETE_FLAG.equals(srtAddUpdateFlag)){
        	if(!isEventLoaded){
        		srtQuery = DELETE_APPLICATION_DETAILS;
        		queryObject = new Object[]{requestedApplicationDVOForUpdate.getM_strEventName(),
            			new BigDecimal(requestedApplicationDVOForUpdate.getM_nRevision()),
            			Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strPlant()),
        				Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strModel()), 
        				Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strMTCType()),
        				Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strMTCOption()),
        				Utility.formatQueryParam(requestedApplicationDVOForUpdate.getM_strPartColorCode())};
				
			} else {
				try{
			        final String procedureCall = replaceSchemaNames("{call --PROC_SCHEMA--.FCS999P(?, ?, ?, ?, ?, ?, ?, ?,?)}");
					Connection connection = null;
					CallableStatement callableSt = null;
					connection = getJdbcTemplateObject().getDataSource()
							.getConnection();
					callableSt = connection
							.prepareCall(procedureCall);
	
					callableSt.setString(1, requestedApplicationDVOForUpdate.getM_strEventName());
					callableSt.setBigDecimal(2, new BigDecimal(requestedApplicationDVOForUpdate.getM_nRevision()));
					callableSt.setString(3, requestedApplicationDVOForUpdate.getM_strPlant());
					callableSt.setString(4, requestedApplicationDVOForUpdate.getM_strModel());
					callableSt.setString(5, requestedApplicationDVOForUpdate.getM_strMTCType());
					callableSt.setString(6, requestedApplicationDVOForUpdate.getM_strMTCOption());
					callableSt.setString(7, requestDVO.getM_userInfoDVO().getM_strUserLogonId());
					callableSt.registerOutParameter(8, Types.VARCHAR);
					callableSt.registerOutParameter(9, Types.VARCHAR);
					callableSt.execute();
					returnCode = callableSt.getString(8);
		            returnMessage = callableSt.getString(9);
		            if(null != returnCode && returnCode.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUCCESS_RETURN_CODE)
		            		&& (null == returnMessage || returnMessage.trim().isEmpty())){
		            	isSuccess = true;
		            } else {
		            	isSuccess = false;
		            }
				}catch (Exception exception) {
					throwDatabaseException(exception);
				}
	            return;
	 		}
        	
        	
        	
        }
        try{
        	//Hard coded login id needs to be updated
			getJdbcTemplateObject().update(srtQuery, queryObject);
		}catch (Exception exception) {
			throwDatabaseException(exception);
		}
	}
	
	public void addApplications(RequestDVO requestDVO) throws ApplicationException{
		
		ListDVO listDVO = (ListDVO)requestDVO.getM_abstractDVO();
		List<RequestedApplicationDVO> lRequestedApplList = listDVO.getList();
		Object[] queryObject =null;
        String srtQuery = null;
		
		try{
			for(RequestedApplicationDVO applicationDVO : lRequestedApplList){
				srtQuery = INSERT_APPLICATION_DETAILS;
	        	queryObject = new Object[]{applicationDVO.getM_strEventName(),
	        			new BigDecimal(applicationDVO.getM_nRevision()),
	        			Utility.formatQueryParam(applicationDVO.getM_strPlant()),
	    				Utility.formatQueryParam(applicationDVO.getM_strModel()), 
	    				Utility.formatQueryParam(applicationDVO.getM_strMTCType()),
	    				Utility.formatQueryParam(applicationDVO.getM_strMTCOption()),
	    				Utility.formatQueryParam(applicationDVO.getM_strPartColorCode()),
	    				Utility.formatQueryParam(applicationDVO.getM_strPlant()),
	    				Utility.formatQueryParam(applicationDVO.getM_strModel()), 
	    				Utility.formatQueryParam(applicationDVO.getM_strMTCType()),
	    				Utility.formatQueryParam(applicationDVO.getM_strMTCOption()),
	    				Utility.formatQueryParam(applicationDVO.getM_strPartColorCode()),
	    				requestDVO.getM_userInfoDVO().getM_strUserLogonId(),"FCERAD1U"}; 
    			getJdbcTemplateObject().update(srtQuery, queryObject);
			}
		}catch (Exception exception) {
			throwDatabaseException(exception);
		}
	        
	}
	
public ResponseDVO addAllApplications(RequestDVO requestDVO) throws ApplicationException{
	String location = CLASS_NAME + ".addAllApplications()";
	 	String returnCode = null;
	 	String returnMessage = null;
	 	HashMapDVO hmapDVO = new HashMapDVO();
		HashMap hmap = new HashMap();
		ResponseDVO responseDVO = new ResponseDVO();
	 	boolean isSuccess = false;
        RequestedApplicationDVO inDVO = (RequestedApplicationDVO) requestDVO.getM_abstractDVO();
        final String procedureCall = replaceSchemaNames("{call --PROC_SCHEMA--.FCS704P(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}");
		Connection connection = null;
		CallableStatement callableSt = null;
		try {
			connection = getJdbcTemplateObject().getDataSource()
					.getConnection();
			callableSt = connection
					.prepareCall(procedureCall);

			callableSt.setString(1, inDVO.getM_strEventName());
			callableSt.setBigDecimal(2, new BigDecimal(inDVO.getM_nRevision()));
			callableSt.setString(3, inDVO.getM_strPriorEvent());
			callableSt.setBigDecimal(4, new BigDecimal(inDVO.getM_nPriorEventRevision()));
			callableSt.setString(5, Utility.formatQueryParam(inDVO.getM_strPlant()));
			callableSt.setBigDecimal(6, null==inDVO.getM_strModelYear() ? null : new BigDecimal(inDVO.getM_strModelYear()));
			callableSt.setString(7, inDVO.getM_strProduct()); 
			callableSt.setString(8, inDVO.getM_strVehicle()); 
			callableSt.setString(9, inDVO.getM_strReqAppModel()); 
			callableSt.setString(10, inDVO.getM_strType());
			callableSt.setString(11, inDVO.getM_strOption());
			callableSt.setString(12, "FCS704P");
			callableSt.setString(13, requestDVO.getM_userInfoDVO().getM_strUserLogonId());
			callableSt.registerOutParameter(14, Types.VARCHAR);
			callableSt.registerOutParameter(15, Types.VARCHAR);
			callableSt.execute();
			returnCode = callableSt.getString(14);
            returnMessage = callableSt.getString(15);
            if(null != returnCode && returnCode.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUCCESS_RETURN_CODE)
            		&& (null == returnMessage || returnMessage.trim().isEmpty())){
            	isSuccess = true;
            } else {
            	isSuccess = false;
            }
		} catch (Exception e) {
			throwDatabaseException(e);
		} finally {
			cleanUp(connection, callableSt, null, location);
		}
		hmap.put(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE, returnMessage);
        hmap.put(ApplicationConstantsIF.APP_CONSTANTS.IS_SUCCESS, isSuccess);
        hmapDVO.setM_hmpMap(hmap);
	     responseDVO.setM_abstractDVO(hmapDVO);
		logger.debug("\n Exiting " + location + " location ");
		return responseDVO;   
	}
		
	


public ResponseDVO searchEventModelCodes(RequestDVO requestDVO)  throws ApplicationException{
	
	logger.debug("\n Entering searchEventModelCodes()");
	
	ResponseDVO responseDVO = new ResponseDVO();
	ListDVO listDVO = new ListDVO();
	HashMapDVO hmdvo = new HashMapDVO();
	Map parameters = new HashMap();
	List<EventModelCodesDVO> outList = new ArrayList<EventModelCodesDVO>();
	
	ListDVO outDVO = new ListDVO();
	
	EventModelCodesDVO inDVO = (EventModelCodesDVO)requestDVO.getM_abstractDVO();

		String whereCondStr = "";
		
		if(inDVO.getM_dblModelyear() != null)
				whereCondStr = whereCondStr + " AND TRIM(EMC.MODEL_YEAR_DATE) = "+inDVO.getM_dblModelyear();

		if(inDVO.getM_strModel() != null && !inDVO.getM_strModel().equalsIgnoreCase(""))
			whereCondStr = whereCondStr + " AND TRIM(EMC.VEHICLE_MODEL_CODE) = '"+inDVO.getM_strModel()+"' ";
		
		if(inDVO.getM_strDoors() != null && !inDVO.getM_strDoors().equalsIgnoreCase(""))
			whereCondStr = whereCondStr + " AND TRIM(EMC.INV_RPT_GROUP_CODE) = '"+inDVO.getM_strDoors()+"' ";
try{
		List<Map<String,Object>> results = getJdbcTemplateObject().queryForList(replaceSchemaNames(SEARCH_EVENT_MODEL_CODE_QUERY.replace("--WHERE_CONDITION--", whereCondStr)));
		
		for(Map map : results){
			
			EventModelCodesDVO dvo = new EventModelCodesDVO();
			dvo.setM_dblModelyear((BigDecimal)map.get("MODEL_YEAR_DATE"));
			dvo.setM_strModel(((String)map.get("CODE_DESC_TEXT")).trim());
			dvo.setM_strDoors(((String)map.get("INV_RPT_GROUP_CODE")).trim());
			dvo.setM_dateEffBegDate((Date)map.get("EFF_BEG_DATE"));
			dvo.setM_dateEffEndDate((Date)map.get("EFF_END_DATE"));
			dvo.setM_strEventModelCode(((String)map.get("EVENT_MODEL_CODE")).trim());
			outList.add(dvo);
		}
		
		outDVO.setList(outList);
		responseDVO.setM_abstractDVO(outDVO);
}catch(Exception exception){
	throwDatabaseException(exception);
}
		logger.debug("\n Exiting searchEventModelCodes()");
		
		return responseDVO;
	}
	public ResponseDVO getEventModelCodeObject(RequestDVO requestDVO)  throws ApplicationException{
		
		logger.debug("\n Entering getEventModelCodeObject()");
		
		ResponseDVO responseDVO = new ResponseDVO();
		EventModelCodesDVO outDVO = null;

		EventModelCodesDVO inDVO = (EventModelCodesDVO)requestDVO.getM_abstractDVO();
try{
		outDVO = getJdbcTemplateObject().queryForObject(GET_MODEL_CODE_QUERY,
												new Object[]{inDVO.getM_strEventModelCode(),inDVO.getM_strDoors()},
												new RowMapper<EventModelCodesDVO>() {

													@Override
													public EventModelCodesDVO mapRow(
															ResultSet rs,
															int arg1)
															throws SQLException {

														EventModelCodesDVO dvo = new EventModelCodesDVO();
														dvo.setM_dblModelyear(rs.getBigDecimal("MODEL_YEAR_DATE"));
														dvo.setM_strModel((rs.getString("VEHICLE_MODEL_CODE")).trim());
														dvo.setM_strDoors((rs.getString("INV_RPT_GROUP_CODE")).trim());
														dvo.setM_dateEffBegDate(rs.getDate("EFF_BEG_DATE"));
														dvo.setM_strEventModelCode((rs.getString("EVENT_MODEL_CODE")).trim());

														return dvo;
													}
													}
												);

		responseDVO.setM_abstractDVO(outDVO);
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting getEventModelCodeObject()");
		
		return responseDVO;
	}
	public void addEventModelCode(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		logger.debug("\n Entering addEventModelCode()");
		
		String sqlCode = "";
		String sqlMsg = "";
		EventModelCodesDVO inDVO = (EventModelCodesDVO)requestDVO.getM_abstractDVO();
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		if(null != requestDVO.getM_userInfoDVO())
			userInfoDVO = requestDVO.getM_userInfoDVO();
		try{
		getJdbcTemplateObject().update(replaceSchemaNames(" CALL --PROC_SCHEMA--.FCS703P (?, ?, ?, ?, ?, ?, ?, ?)"), inDVO.getM_strEventModelCode(), 
																			    inDVO.getM_strDoors(),
																			    inDVO.getM_strModel(),
																			    inDVO.getM_dblModelyear(),
																			    Utility.convertFromUtilDateToStr(inDVO.getM_dateEffBegDate(), "yyyy-MM-dd"),
																			    userInfoDVO.getM_strUserLogonId(),
																			    sqlCode,
																			    sqlMsg);
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		
		logger.debug("\n Exiting addEventModelCode()");
		
	}
	public void deleteEvenModelCode(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		logger.debug("\n Entering deleteEvenModelCode()");
		
		EventModelCodesDVO inDVO = (EventModelCodesDVO)requestDVO.getM_abstractDVO();
		try{
		getJdbcTemplateObject().update(DELETE_EVENT_MODEL_CODE,new Object[]{inDVO.getM_strEventModelCode(),inDVO.getM_strDoors()});
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting deleteEvenModelCode()");
		
	}
	public ResponseDVO searchRawMaterialSupplier(RequestDVO requestDVO)  throws ApplicationException{
		
		logger.debug("\n Entering searchRawMaterialSupplier()");
		
		ResponseDVO responseDVO = new ResponseDVO();
		ListDVO listDVO = new ListDVO();
		HashMapDVO hmdvo = new HashMapDVO();
		Map parameters = new HashMap();
		List<RawMaterialSupplierDVO> outList = new ArrayList<RawMaterialSupplierDVO>();
		
		ListDVO outDVO = new ListDVO();
		
		RawMaterialSupplierDVO inDVO = (RawMaterialSupplierDVO)requestDVO.getM_abstractDVO();

		String whereCondStr = "";
	
		if(inDVO.getM_strSupplierNumber() != null && !inDVO.getM_strSupplierNumber().equalsIgnoreCase(""))
				whereCondStr = whereCondStr + " TRIM(SUPPLIER_NO) = '"+inDVO.getM_strSupplierNumber()+"' ";

		if(inDVO.getM_strHAMPlantLocCode() != null && !inDVO.getM_strHAMPlantLocCode().equalsIgnoreCase("")){
			
			if(whereCondStr.length() == 0)
				whereCondStr = whereCondStr + " TRIM(HAM_PLANT_LOC_CODE) = '"+inDVO.getM_strHAMPlantLocCode()+"' ";
			else
				whereCondStr = whereCondStr + " AND TRIM(HAM_PLANT_LOC_CODE) = '"+inDVO.getM_strHAMPlantLocCode()+"' ";
		}
			
		
		if(inDVO.getM_strVehicleModelCode() != null && !inDVO.getM_strVehicleModelCode().equalsIgnoreCase("")){
			
			if(whereCondStr.length() == 0)
				whereCondStr = whereCondStr + " TRIM(VEHICLE_MODEL_CODE) = '"+inDVO.getM_strVehicleModelCode()+"' ";
			else
				whereCondStr = whereCondStr + " AND TRIM(VEHICLE_MODEL_CODE) = '"+inDVO.getM_strVehicleModelCode()+"' ";
			
		}
			
		if(whereCondStr.length() != 0)
			whereCondStr = " WHERE " + whereCondStr;
		try{
		List<Map<String,Object>> results = getJdbcTemplateObject().queryForList(SEARCH_RAW_MATERIAL_SUPPLIER_QUERY.replace("--WHERE_CONDITION--", whereCondStr));
		
		for(Map map : results){

			
			RawMaterialSupplierDVO dvo = new RawMaterialSupplierDVO();
			dvo.setM_strSupplierNumber(((String)map.get("SUPPLIER_NO")).trim());
			dvo.setM_strHAMPlantLocCode(((String)map.get("HAM_PLANT_LOC_CODE")).trim());
			dvo.setM_strVehicleModelCode(((String)map.get("VEHICLE_MODEL_CODE")).trim());
			dvo.setM_strCalcMethod(((String)map.get("CALCULATION_METHOD")).trim());
			dvo.setM_strISOCurrencyCode(((String)map.get("ISO_CURRENCY_CODE")).trim());
			dvo.setM_strRawMaterialCode(((String)map.get("RAW_MATERIAL_CODE")).trim());
			outList.add(dvo);
		}
		
		outDVO.setList(outList);
		responseDVO.setM_abstractDVO(outDVO);
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting searchRawMaterialSupplier()");
		
		return responseDVO;
	}
	public void deleteRawMaterialSupplier(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		logger.debug("\n Entering deleteRawMaterialSupplier()");
		try{
		RawMaterialSupplierDVO inDVO = (RawMaterialSupplierDVO)requestDVO.getM_abstractDVO();
		
		getJdbcTemplateObject().update(DELETE_RAW_MATERIAL_SUPPLIER,new Object[]{inDVO.getM_strSupplierNumber(),inDVO.getM_strHAMPlantLocCode(),inDVO.getM_strVehicleModelCode()});
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting deleteRawMaterialSupplier()");
		
	}

	public void deleteDailyExchangeRate(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		logger.debug("\n Entering deleteDailyExchangeRate()");
		
		DailyExchangeRateDVO inDVO = (DailyExchangeRateDVO)requestDVO.getM_abstractDVO();
		try{
		getJdbcTemplateObject().update(DELETE_DAILY_EXCHANGE_RATE,new Object[]{inDVO.getM_strCurrencyCode(),inDVO.getM_dateDateField()});
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting deleteDailyExchangeRate()");
		
	}
	
	public void deleteRawMaterialPrice(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		logger.debug("\n Entering deleteRawMaterialPrice()");
		
		RawMaterialPriceDVO inDVO = (RawMaterialPriceDVO)requestDVO.getM_abstractDVO();
		try{
		getJdbcTemplateObject().update(DELETE_RAW_MATERIAL_PRICE,new Object[]{inDVO.getM_strRawMaterialCode(),inDVO.getM_dateDateField()});
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting deleteRawMaterialPrice()");
		
	}
	public ResponseDVO searchESSBaseModels(RequestDVO requestDVO)  throws ApplicationException{
		
		logger.debug("\n Entering searchESSBaseModels()");
		
		ResponseDVO responseDVO = new ResponseDVO();
		ListDVO listDVO = new ListDVO();
		HashMapDVO hmdvo = new HashMapDVO();
		Map parameters = new HashMap();
		List<ESSBaseModelDVO> outList = new ArrayList<ESSBaseModelDVO>();
		
		ListDVO outDVO = new ListDVO();
		
		ESSBaseModelDVO inDVO = (ESSBaseModelDVO)requestDVO.getM_abstractDVO();
		try{
		List<Map<String,Object>> results = getJdbcTemplateObject().queryForList(POPULATE_APPLICATIONS_GRID,inDVO.getM_strProductIdCode(),inDVO.getM_strEventType());
		
		for(Map map : results){
			
			ESSBaseModelDVO dvo = new ESSBaseModelDVO();
			dvo.setM_strTargetModel(((String)map.get("TGT_MODEL_DEV_CODE")).trim());
			dvo.setM_strEventType(((String)map.get("EVENT_TYPE")).trim());
			dvo.setM_strProductIdCode(((String)map.get("PRODUCT_ID_CODE")).trim());
			
			outList.add(dvo);
		}
		
		outDVO.setList(outList);
		responseDVO.setM_abstractDVO(outDVO);
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting searchESSBaseModels()");
		
		return responseDVO;
	}
	public void addESSBaseModel(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		logger.debug("\n Entering addESSBaseModel()");
		
		ESSBaseModelDVO inDVO = (ESSBaseModelDVO)requestDVO.getM_abstractDVO();
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		if(null != requestDVO.getM_userInfoDVO())
			userInfoDVO = requestDVO.getM_userInfoDVO();
		try{
		getJdbcTemplateObject().update(INSERT_ESSBASE_MODEL,new Object[]{inDVO.getM_strTargetModel(),inDVO.getM_strEventType(),inDVO.getM_strProductIdCode(),userInfoDVO.getM_strUserLogonId()});
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting addESSBaseModel()");
		
	}
	public void deleteESSBaseModel(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		logger.debug("\n Entering deleteESSBaseModel()");
		
		ESSBaseModelDVO inDVO = (ESSBaseModelDVO)requestDVO.getM_abstractDVO();
		try{
		getJdbcTemplateObject().update(DELETE_ESSBASE_MODEL,new Object[]{inDVO.getM_strTargetModel(),inDVO.getM_strEventType(),inDVO.getM_strProductIdCode()});
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting deleteESSBaseModel()");
		
	}
	
	public void deleteEventActivity(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		logger.debug("\n Entering deleteESSBaseModel()");
		
		MaintainEventActivityDVO inDVO = (MaintainEventActivityDVO)requestDVO.getM_abstractDVO();
		try{
		getJdbcTemplateObject().update(DELETE_EVENT_ACTIVITY,new Object[]{inDVO.getM_strCostEventName(),inDVO.getM_decEventRevNo(),inDVO.getM_strEventActCode()});
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting deleteESSBaseModel()");
		
	}
	public void updateRawMaterialSupplier(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		logger.debug("\n Entering updateRawMaterialSupplier()");
		
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		RawMaterialSupplierDVO inDVO = (RawMaterialSupplierDVO)requestDVO.getM_abstractDVO();
		try{
		if(null != requestDVO.getM_userInfoDVO())
			userInfoDVO = requestDVO.getM_userInfoDVO();
		getJdbcTemplateObject().update(UPDATE_RAW_MATERIAL_SUPPLIER,new Object[]{inDVO.getM_strCalcMethod(),
																				 inDVO.getM_strISOCurrencyCode(),
																				 inDVO.getM_strRawMaterialCode(),
																				 userInfoDVO.getM_strUserLogonId(),
																				 inDVO.getM_strSupplierNumber(),
																				 inDVO.getM_strHAMPlantLocCode(),
																				 inDVO.getM_strVehicleModelCode()});
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting updateRawMaterialSupplier()");
		
	}
	public ResponseDVO searchMTODetails(RequestDVO requestDVO)  throws ApplicationException{
		String location = CLASS_NAME + ".searchMTODetails()";
		logger.debug("Entered : " + location);
		
		Connection connection = null;
        CallableStatement callableSt = null;
        ResultSet rs = null;
        
		ResponseDVO responseDVO = new ResponseDVO();
		ListDVO listDVO = new ListDVO();
		List<MTOSearchDVO> mtoList = new ArrayList<MTOSearchDVO>();
		MTOSearchDVO mtoSearchDVO = (MTOSearchDVO)requestDVO.getM_abstractDVO();
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		
        try{
        	if(null != requestDVO.getM_userInfoDVO())
    			userInfoDVO = requestDVO.getM_userInfoDVO();
        	if(null == mtoSearchDVO.getM_strModelYear() || mtoSearchDVO.getM_strModelYear().isEmpty()){
        		mtoSearchDVO.setM_strModelYear("0");
        	}
            connection = getJdbcTemplateObject().getDataSource().getConnection();
            callableSt = connection.prepareCall(replaceSchemaNames(GET_MTO_DETAILS));
            callableSt.setDouble(1, Double.valueOf(mtoSearchDVO.getM_strModelYear()));
            callableSt.setString(2, mtoSearchDVO.getM_strVehicle());
            callableSt.setString(3, mtoSearchDVO.getM_strTargetMarket());
            callableSt.setString(4, mtoSearchDVO.getM_strDoorQty());
            callableSt.setString(5, mtoSearchDVO.getM_strPlant());
            callableSt.setString(6, mtoSearchDVO.getM_strModel());
            callableSt.setString(7, mtoSearchDVO.getM_strType());
            callableSt.setString(8, mtoSearchDVO.getM_strOption());
            callableSt.setString(9, mtoSearchDVO.getM_strGrade()); 
            callableSt.setString(10, mtoSearchDVO.getM_strCategory());
            callableSt.setString(11, "FCBTAS1G");
            callableSt.setString(12, userInfoDVO.getM_strUserLogonId());
            callableSt.registerOutParameter(13, Types.VARCHAR);
            callableSt.registerOutParameter(14, Types.VARCHAR);
            boolean results = false;
            results = callableSt.execute();
            MTOSearchDVO mtoDetailDVO =  null;
			int rscount = -1;
		    do {
		       if (results) {
		    	  rs = callableSt.getResultSet();
		    	  int resultCount = 0;
		          while(rs.next()) {
		        	  mtoDetailDVO = new MTOSearchDVO();
		        	  mtoDetailDVO.setM_intKey(++resultCount);
		        	  mtoDetailDVO.setM_strTargetMarket(rs.getString(2));
		        	  mtoDetailDVO.setM_strDoorQty(rs.getString(3));
		        	  mtoDetailDVO.setM_strPlant(rs.getString(5));
		        	  mtoDetailDVO.setM_strModel(rs.getString(6));
		        	  mtoDetailDVO.setM_strType(rs.getString(7));
		        	  mtoDetailDVO.setM_strOption(rs.getString(8));
		        	  mtoDetailDVO.setM_strGrade(rs.getString(10));
		        	  mtoDetailDVO.setM_strLine(rs.getString(11));
		        	  mtoList.add(mtoDetailDVO);
	              }
		          rs.close();
		          break;
		       } else {
		    	   rscount = callableSt.getUpdateCount();
		       }
		       results = callableSt.getMoreResults();
		    } while (results || rscount != -1);
		    listDVO.setList(mtoList);
           }catch (SQLException exception) {
           throwDatabaseException(exception);
           } finally {
        	   if(connection != null){
        		   try {
        			   connection.close();
        		   } catch (SQLException exception) {
        			   throwDatabaseException(exception);
        		   }
        	   }   
        	   if(callableSt != null){
        		   try {
        			   callableSt.close();
        		   } catch (SQLException exception) {
        			   throwDatabaseException(exception);
        		   }
        	   }
        	   if(rs != null){
        		   try {
        			   rs.close();
        		   } catch (SQLException exception) {
        			   throwDatabaseException(exception);
        		   }
        	   }
            }
        responseDVO.setM_abstractDVO(listDVO);
	    logger.debug("Exiting : " + location);
        return responseDVO;
	}
	
	public ResponseDVO createUpdateEvent(RequestDVO requestDVO) throws ApplicationException{

		String sqlCode = "";
		String sqlMsg = "";
		Date currentdate = new Date();
	    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
	    String formattedDate = formatter.format(currentdate);
		ResponseDVO responseDVO = new ResponseDVO();
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		String strBudgetEventYear = null;
		formatter = new SimpleDateFormat("yyyy");
	    String strCurrentYear = String.valueOf(Integer.parseInt(formatter.format(currentdate)));
		String strCalculatedYear = null;
		try {
			if(null != requestDVO.getM_userInfoDVO())
				userInfoDVO = requestDVO.getM_userInfoDVO();
		if(eventDVO.isM_bIsEventLoaded()){
			if(eventDVO.isM_boolIsFrozen())
				getJdbcTemplateObject().update(UPDATE_FROZEN_LOADED_EVENTS,new Object[]{
						eventDVO.getM_bExcludeEventPopupList()? 1 :0,
						requestDVO.getM_userInfoDVO().getM_strUserLogonId(),
						currentdate,//timestamp
						eventDVO.getM_strEventName(),
						new BigDecimal(eventDVO.getM_nEventRevision().toString())
						
				});
			else
				getJdbcTemplateObject().update(UPDATE_UNFROZEN_LOADED_EVENTS,new Object[]{
						eventDVO.getM_strEventDesc(),
						eventDVO.getM_bExcludeEventPopupList()? 1 :0,
						requestDVO.getM_userInfoDVO().getM_strUserLogonId(),
						currentdate,//timestamp
						eventDVO.getM_strBeginDate(),
						eventDVO.getM_strEndDate(),
						eventDVO.getM_strEventName(),
						new BigDecimal(eventDVO.getM_nEventRevision().toString())
				});
		}else{
			if("BUCE".equals(eventDVO.getM_strEventType())){
				strCalculatedYear = strCurrentYear;
			} else if("MPCE".equals(eventDVO.getM_strEventType()) || "NMCE".equals(eventDVO.getM_strEventType())){
				strCalculatedYear =  eventDVO.getM_strEventCreationYear();
			}
			
			
				if("BUCE".equals(eventDVO.getM_strEventType())){
					
					getJdbcTemplateObject().update(DELETE_AVAILABLE_ACTUAL_BUDGET_EVENT,new Object[]{
							eventDVO.getM_strEventName(),new BigDecimal(eventDVO.getM_nEventRevision().toString()),
							1 });
					if(null!=eventDVO.getM_strAvailableActualEvents()&&!eventDVO.getM_strAvailableActualEvents().isEmpty()){
						getJdbcTemplateObject().update(INSERT_ACTUAL_EVENT,new Object[]{
								eventDVO.getM_strEventName(),new BigDecimal(eventDVO.getM_nEventRevision().toString()),
								eventDVO.getM_strAvailableActualEvents(), new BigDecimal(eventDVO.getM_nAvailableActualEventsRevision().toString()),
								userInfoDVO.getM_strUserLogonId()});
					}
					
					if(null!=eventDVO.getM_strAvailableBudgetEvents()&&!eventDVO.getM_strAvailableBudgetEvents().isEmpty()){
						getJdbcTemplateObject().update(INSERT_BUDGET_EVENT,new Object[]{
								eventDVO.getM_strEventName(),new BigDecimal(eventDVO.getM_nEventRevision().toString()),
								eventDVO.getM_strAvailableBudgetEvents(), new BigDecimal(eventDVO.getM_nAvailableBudgetEventsRevision().toString()),
								userInfoDVO.getM_strUserLogonId()});
					}
					/**
					 * Project Id: PR03601 CART 2 Phase 3.
					 * Changes Done: Inserting IPS Budget Event as previous event for IPS Events only
					 * Added below IF clause 
					 */
					if(requestDVO.getM_userInfoDVO().getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.IPS_HAM_Administrator.value)
							|| requestDVO.getM_userInfoDVO().getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.IPS_HCM_Administrator.value)
							||requestDVO.getM_userInfoDVO().getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.IPS_HMA_Administrator.value)
							||requestDVO.getM_userInfoDVO().getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.IPS_HMIN_Administrator.value)
							||requestDVO.getM_userInfoDVO().getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.IPS_HDM_Administrator.value))
					{
						if(null!=eventDVO.getM_strAvailableIPSBudgetEvents()&&!eventDVO.getM_strAvailableIPSBudgetEvents().isEmpty()){
							getJdbcTemplateObject().update(INSERT_IPS_BUDGET_EVENT,new Object[]{
									eventDVO.getM_strEventName(),new BigDecimal(eventDVO.getM_nEventRevision().toString()),
									eventDVO.getM_strAvailableIPSBudgetEvents(), new BigDecimal(eventDVO.getM_nAvailableIPSBudgetEventsRevision().toString()),
									userInfoDVO.getM_strUserLogonId()});
						}
					}

				}
				
				/**
				 * Project Id: PR03601 CART 2 Phase 2.
				 * Changes Done: Commenting the Frame, Engine and Mission dates. Passing as null to SP.
				 * Added two new params at the end Begin Date and End Date (before sqlCode). 
				 */
				
				getJdbcTemplateObject().update(replaceSchemaNames(ADD_NEW_EVENT), strCalculatedYear != null ? new BigDecimal(strCalculatedYear) : 0, 
						"M",eventDVO.getM_strEventName().toUpperCase(),eventDVO.getM_nEventRevision().toString(),
						eventDVO.getM_strEventType(), eventDVO.getM_strEventDesc().toUpperCase(),
						"BUCE".equals(eventDVO.getM_strEventType()) ? "PC" : eventDVO.getM_strPartSource() ,"", 
						null,//null!=eventDVO.getM_dateFrameDate() ?Utility.convertFromUtilDateToStr(eventDVO.getM_dateFrameDate(), "yyyy-MM-dd"): formattedDate,
						"",
						null,//null!=eventDVO.getM_dateEngineDate() ? Utility.convertFromUtilDateToStr(eventDVO.getM_dateEngineDate(), "yyyy-MM-dd") : formattedDate,
						"",
						null,//null!=eventDVO.getM_dateMissionDate() ? Utility.convertFromUtilDateToStr(eventDVO.getM_dateMissionDate(), "yyyy-MM-dd"): formattedDate,
						"",
						formattedDate,formattedDate, "BUCE".equals(eventDVO.getM_strEventType()) ? Utility.convertFromUtilDateToStr(eventDVO.getM_dateCostEffDate(), "yyyy-MM-dd") : formattedDate,
						"BUCE".equals(eventDVO.getM_strEventType()) ? Utility.convertFromUtilDateToStr(eventDVO.getM_dateBudgetEffDate(), "yyyy-MM-dd")  : formattedDate,
						"BUCE".equals(eventDVO.getM_strEventType()) ? new BigDecimal(String.valueOf(eventDVO.getM_nBudgetMonth())): new BigDecimal("15"),eventDVO.getM_bExcludeEventPopupList()? 1 :0,
						eventDVO.getM_bE2event()? 1 :0, eventDVO.getM_bGenAmortizationVol()? 1 :0,eventDVO.getM_bCarryFwdPrevEvent()== null || !eventDVO.getM_bCarryFwdPrevEvent()? 0 :1,
						userInfoDVO.getM_strUserLogonId(),
						null!=eventDVO.getM_strBeginDate() ? eventDVO.getM_strBeginDate() : null,
						null!=eventDVO.getM_strEndDate() ? eventDVO.getM_strEndDate() : null,
				    sqlCode,
				    sqlMsg);
								
				
		}
		} catch (Exception exception) {
			// TODO Auto-generated catch block
			throwDatabaseException(exception);
		}
		
		return responseDVO;
	}
	
	public ResponseDVO createUpdateE2aEvent(RequestDVO requestDVO) throws ApplicationException {
		
		ResponseDVO responseDVO = new ResponseDVO();
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		eventDVO = new EventDVO();
		String returnCode = "";
		String returnMessage = "";
		Date currentdate = new Date();
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
		String formattedDate = formatter.format(currentdate);
		
		Connection connection = null;
        CallableStatement callableStmt = null;
        boolean isSuccess = false;
        
		try{
			if(requestDVO != null){
				userInfoDVO = requestDVO.getM_userInfoDVO();
				eventDVO = (EventDVO) requestDVO.getM_abstractDVO();
			}
			
				getJdbcTemplateObject().update(DELETE_AVAILABLE_ACTUAL_NM_EVENT,new Object[]{
						eventDVO.getM_strEventName(),new BigDecimal(eventDVO.getM_nEventRevision().toString()),
						1 });
				
				getJdbcTemplateObject().update(INSERT_ACTUAL_EVENT_E2A,new Object[]{
						eventDVO.getM_strEventName(),new BigDecimal(eventDVO.getM_nEventRevision().toString()),
						eventDVO.getM_strActEventNameForE2a(), new BigDecimal(eventDVO.getM_nActEventRevisionForE2a().toString()),
						userInfoDVO.getM_strUserLogonId()});
				
				getJdbcTemplateObject().update(INSERT_NEW_MODEL_EVENT_E2A,new Object[]{
						eventDVO.getM_strEventName(),new BigDecimal(eventDVO.getM_nEventRevision().toString()),
						eventDVO.getM_strNmEventNameForE2a(), new BigDecimal(eventDVO.getM_nNmEventRevisionForE2a().toString()),
						userInfoDVO.getM_strUserLogonId()});
				
		        String query = replaceSchemaNames(ADD_NEW_E2A_EVENT);
	        	final String procedureCall = "{" +query +"}";
	        	connection = getJdbcTemplateObject().getDataSource().getConnection();
	        	callableStmt = connection.prepareCall(procedureCall);
	        	
	        	callableStmt.setBigDecimal(1, new BigDecimal(eventDVO.getM_strEventCreationYear()));
	        	callableStmt.setString(2, "M");
	        	callableStmt.setString(3, eventDVO.getM_strEventName());
	        	callableStmt.setString(4, eventDVO.getM_nEventRevision().toString());
	        	callableStmt.setString(5, eventDVO.getM_strEventType());
	        	callableStmt.setString(6, eventDVO.getM_strEventDesc());
	        	callableStmt.setString(7, "");
	        	callableStmt.setString(8, "");
	        	callableStmt.setDate(9, null);
	        	callableStmt.setString(10, "");
	        	callableStmt.setDate(11, null);
	        	callableStmt.setString(12, "");
	        	callableStmt.setDate(13, null);
	        	callableStmt.setString(14, "");
	        	callableStmt.setString(15, formattedDate);
	        	callableStmt.setString(16, formattedDate);
	        	callableStmt.setString(17, formattedDate);
	        	callableStmt.setString(18, formattedDate);
	        	callableStmt.setBigDecimal(19, new BigDecimal("15"));
	        	callableStmt.setInt(20, 0);
	        	callableStmt.setInt(21, 0);
	        	callableStmt.setInt(22, 0);
	        	callableStmt.setInt(23, 0);
	        	callableStmt.setString(24, userInfoDVO.getM_strUserLogonId());
	        	callableStmt.setTimestamp(25, null);
	        	callableStmt.setTimestamp(26, null);
	        	callableStmt.registerOutParameter(27, Types.VARCHAR);
				callableStmt.registerOutParameter(28, Types.VARCHAR);
	        	
	        	boolean flag = callableStmt.execute();
	            returnCode = callableStmt.getString(27);
				returnMessage = callableStmt.getString(28);
				
				if(null != returnCode && returnCode.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUCCESS_RETURN_CODE)
	            		&& (null == returnMessage || returnMessage.trim().isEmpty())){
	            	isSuccess = true;
	            } else {
	            	isSuccess = false;
	            }
				
				HashMap hmap = new HashMap();
				HashMapDVO hashMapDVO = new HashMapDVO();
				hmap.put(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE, returnMessage);
		        hmap.put(ApplicationConstantsIF.APP_CONSTANTS.IS_SUCCESS, isSuccess);
		        hashMapDVO.setM_hmpMap(hmap);
		 	   	responseDVO.setM_abstractDVO(hashMapDVO);
		}
		catch(Exception ex){
			ex.printStackTrace();
			throwDatabaseException(ex);
		}
		
		finally {
        	cleanUp(connection, callableStmt, null, EventCreationDAO.class.getName() +".createUpdateE2aEvent");
        }
		 		
		return responseDVO;
	}
	
	public ResponseDVO getEventDetails(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		logger.debug("\n Entering getEventDetails()");
		
		HashMap hMap = new HashMap();
		EventDVO inDVO = (EventDVO)requestDVO.getM_abstractDVO();
		ResponseDVO responseDVO = new ResponseDVO();
		List<Map<String,Object>> results = null;
		EventDetailsDVO eventDetailsDVO = new EventDetailsDVO();
		try{
		results = getJdbcTemplateObject().queryForList(GET_EVENT_DETAILS,new Object[]{inDVO.getM_strEventName(),new BigDecimal(inDVO.getM_nEventRevision().toString())});
		for(Map map : results){
			
			eventDetailsDVO.setM_dateFromDCPTEffDate((Date)map.get("FRM_DCPT_EFF_DATE"));
			
			if(map.get("PART_SOURCE_CODE") == null)
				eventDetailsDVO.setM_strPartSourceCode(null);
			else
				eventDetailsDVO.setM_strPartSourceCode(map.get("PART_SOURCE_CODE").toString().trim());
			
			eventDetailsDVO.setM_dateEngDCPTEffDate((Date)map.get("ENG_DCPT_EFF_DATE"));
			eventDetailsDVO.setM_datetranDCPTEffDate((Date)map.get("TRAN_DCPT_EFF_DATE"));
			eventDetailsDVO.setM_intEventVisibleCode(map.get("EVENT_VISIBLE_CODE") != null ? Integer.parseInt(map.get("EVENT_VISIBLE_CODE").toString()) : null);
			eventDetailsDVO.setM_intE2EventCode(map.get("E2_EVENT_CODE") != null ? Integer.parseInt(map.get("E2_EVENT_CODE").toString()) : null);
			eventDetailsDVO.setM_intCalcAmortCode(map.get("CALC_AMORT_CODE") != null ? Integer.parseInt(map.get("CALC_AMORT_CODE").toString()) : null);
			eventDetailsDVO.setM_intSupCostTranCode(map.get("SUP_COST_TRAN_CODE") != null ? Integer.parseInt(map.get("SUP_COST_TRAN_CODE").toString()) : null);
			eventDetailsDVO.setM_dateCostEffDate((Date)map.get("COST_BEG_EFF_DATE"));
			eventDetailsDVO.setM_dateBudgetEffDate((Date)map.get("BUD_BEG_EFF_DATE"));
			eventDetailsDVO.setM_nBudgetMonth(map.get("BUD_MO_PER_QTY") != null ? Integer.parseInt(map.get("BUD_MO_PER_QTY").toString()) : null);
			eventDetailsDVO.setM_datePhPayStartDate((Date)map.get("PH_PAY_START_DATE"));
			eventDetailsDVO.setM_datePhPayEndDate((Date)map.get("PH_PAY_END_DATE"));
			eventDetailsDVO.setM_strEventDate(map.get("PH_CMS_EVENT_DATE") != null ? map.get("PH_CMS_EVENT_DATE").toString() : null);
			

			if(map.get("PRODUCT_ID_CODE") == null)
				eventDetailsDVO.setM_strProductIdCode(null);
			else
				eventDetailsDVO.setM_strProductIdCode(map.get("PRODUCT_ID_CODE").toString().trim());
		}

				

		Object[] objSearchParams = null;
		results = null;
		objSearchParams =  new Object[] {inDVO.getM_strEventName(),new BigDecimal(String.valueOf(inDVO.getM_nEventRevision()))};
		
		if(inDVO.getM_strEventName().contains("IPS")&&!inDVO.getM_strEventName().contains("KI")){
			results = getJdbcTemplateObject().queryForList(FETCH_AVAILABLE_ACTUAL_IPS_EVENT, objSearchParams);
			for(Map map : results){
				if("P".equals(Utility.trimStringValue(((String)map.get("EVENT_SOURCE_CODE"))))){
					eventDetailsDVO.setM_strAvailableMonthlyEventsForIPS(Utility.trimStringValue(((String)map.get("EVENT_NAME_TIMESTAMP"))));
				}else if("S".equals(Utility.trimStringValue(((String)map.get("EVENT_SOURCE_CODE"))))){
					eventDetailsDVO.setM_strAvailableIPSEventsForIPS(Utility.trimStringValue(((String)map.get("EVENT_NAME_TIMESTAMP"))));
				}
			}
		}else{
			results = getJdbcTemplateObject().queryForList(FETCH_AVAILABLE_ACTUAL_BUDGETEVENT, objSearchParams);
			for(Map map : results){
				if("P".equals(Utility.trimStringValue(((String)map.get("EVENT_SOURCE_CODE"))))){
					eventDetailsDVO.setM_strAvailableActualEvents(Utility.trimStringValue(((String)map.get("PRIOR_EVENT_NAME")))+"@_@"+
							Utility.trimStringValue( ((BigDecimal)map.get("PRIOR_EVENT_REV_NO")).toString() ));
				}else if("C".equals(Utility.trimStringValue(((String)map.get("EVENT_SOURCE_CODE"))))){
					eventDetailsDVO.setM_strAvailableBudgetEvents(Utility.trimStringValue(((String)map.get("PRIOR_EVENT_NAME")))+"@_@"+
							Utility.trimStringValue( ((BigDecimal)map.get("PRIOR_EVENT_REV_NO")).toString() ));
				}
				else if("B".equals(Utility.trimStringValue(((String)map.get("EVENT_SOURCE_CODE"))))){
					eventDetailsDVO.setM_strAvailableIPSBudgetEvents(Utility.trimStringValue(((String)map.get("PRIOR_EVENT_NAME")))+"@_@"+
							Utility.trimStringValue( ((BigDecimal)map.get("PRIOR_EVENT_REV_NO")).toString() ));
				}
			}
		}
		} catch (Exception exception) {
			// TODO Auto-generated catch block
			throwDatabaseException(exception);
		}
			
		hMap.put(ApplicationConstantsIF.HMAP_KEY.EVENT_DETAILS,eventDetailsDVO);
		HashMapDVO hashMapDVO = new HashMapDVO();
        hashMapDVO.setM_hmpMap(hMap);
        responseDVO.setM_abstractDVO(hashMapDVO);  

		logger.debug("\n Exiting getEventDetails()");

		return responseDVO;
	}
	public ResponseDVO getCostChangeReasonList(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		HashMapDVO hmdvo = new HashMapDVO();
		List<CostChangeReasonDVO> arlCostChangeReasonList = new ArrayList<CostChangeReasonDVO>();
		List<CostChangeReasonDVO> arlCostBegEffDateList = new ArrayList<CostChangeReasonDVO>();

		HashMap hMap = new HashMap();
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		List<Map<String,Object>> results = null;
		Object[] objSearchParams = null;
		int rowCount = 0;
		objSearchParams =  new Object[] {eventDVO.getM_strEventName(),new BigDecimal(eventDVO.getM_nEventRevision())};
		try {
			results = getJdbcTemplateObject().queryForList(eventDVO.isM_bIsEventLoaded() ? GET_COST_CHANGE_REASON : GET_COST_CHANGE_REASON_NOT_LOADED, objSearchParams);
			for(Map map : results){
				
				CostChangeReasonDVO costChangeReasonDVO = new CostChangeReasonDVO();
				
				costChangeReasonDVO.setM_nRowKeyID(rowCount++);
				costChangeReasonDVO.setM_strEventName(Utility.trimStringValue(((String)map.get("PH_COST_EVENT_NAME"))));
				costChangeReasonDVO.setM_nEventRevision(Integer.parseInt(Utility.trimStringValue(String.valueOf((BigDecimal)map.get("EVENT_REV_NO")))));
				costChangeReasonDVO.setM_strCostCategory(Utility.trimStringValue(((String)map.get("COST_CHG_CAT_DESC"))));
				costChangeReasonDVO.setM_strCostChangeCode(Utility.trimStringValue(((String)map.get("COST_CHG_CAT_CODE"))));
				costChangeReasonDVO.setM_strPriority(Utility.trimStringValue(String.valueOf((BigDecimal)map.get("COST_CHG_PRI_CODE"))));
				costChangeReasonDVO.setM_strDescription(Utility.trimStringValue(((String)map.get("COST_CHANGE_DESC"))));
				costChangeReasonDVO.setM_strCostCategoryCode(Utility.trimStringValue(((String)map.get("COST_CHANGE_CODE"))));
				
				arlCostChangeReasonList.add(costChangeReasonDVO);
			}
			rowCount = 0;
			results = getJdbcTemplateObject().queryForList(GET_COST_CHANGE_ACTIVITY_BY_MONTH, objSearchParams);
			for(Map map : results){
				
				CostChangeReasonDVO costChangeReasonDVO = new CostChangeReasonDVO();
				
				costChangeReasonDVO.setM_nRowKeyID(rowCount++);
				if(null!=map.get("COST_BEG_EFF_DATE")){
					costChangeReasonDVO.setM_dateCostBegEffDate((Date)map.get("COST_BEG_EFF_DATE"));
				}
				
				arlCostBegEffDateList.add(costChangeReasonDVO);
			}
		} catch (Exception exception) {
			// TODO Auto-generated catch block
			throwDatabaseException(exception);
		}
		hMap.put(ApplicationConstantsIF.HMAP_KEY.COST_CHANGE_REASON_LIST,arlCostChangeReasonList);
		hMap.put(ApplicationConstantsIF.HMAP_KEY.COST_BEG_EFF_DATE_LIST,arlCostBegEffDateList);
		HashMapDVO hashMapDVO = new HashMapDVO();
        hashMapDVO.setM_hmpMap(hMap);
        responseDVO.setM_abstractDVO(hashMapDVO);    
		
        return responseDVO;
	}
	
	public ResponseDVO modifyCostChangeReason(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		CostChangeReasonDVO costChangeReasonDVO = null;
		String strCostChangeReasonFlag = null; 
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		HashMapDVO hmapDVO = new HashMapDVO();
		hmapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
		costChangeReasonDVO = (CostChangeReasonDVO) hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.COST_CHANGE_DVO);
		strCostChangeReasonFlag = (String)hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.COST_CHANGE_FLAG);
		if(null != requestDVO.getM_userInfoDVO())
			userInfoDVO = requestDVO.getM_userInfoDVO();
		try{
			if(ApplicationConstantsIF.APP_CONSTANTS.ADD_FLAG.equals(strCostChangeReasonFlag)){
				getJdbcTemplateObject().update(INSERT_COST_CHANGE_REASON,new Object[]{
						costChangeReasonDVO.getM_strEventName(),new BigDecimal(costChangeReasonDVO.getM_nEventRevision()),
						costChangeReasonDVO.getM_strPriority(),costChangeReasonDVO.getM_strCostCategory(), costChangeReasonDVO.getM_strCostChangeCode(),
						userInfoDVO.getM_strUserLogonId() });
			}else if(ApplicationConstantsIF.APP_CONSTANTS.UPDATE_FLAG.equals(strCostChangeReasonFlag)){
				getJdbcTemplateObject().update(UPDATE_COST_CHANGE_REASON,new Object[]{costChangeReasonDVO.getM_strCostChangeCode(),userInfoDVO.getM_strUserLogonId(),
						costChangeReasonDVO.getM_strEventName(),new BigDecimal(costChangeReasonDVO.getM_nEventRevision()),
						costChangeReasonDVO.getM_strPriority(),costChangeReasonDVO.getM_strCostCategory()});
			}else if(ApplicationConstantsIF.APP_CONSTANTS.DELETE_FLAG.equals(strCostChangeReasonFlag)){
				getJdbcTemplateObject().update(DELETE_COST_CHANGE_REASON,new Object[]{
						costChangeReasonDVO.getM_strEventName(),new BigDecimal(costChangeReasonDVO.getM_nEventRevision()),
						costChangeReasonDVO.getM_strPriority(),costChangeReasonDVO.getM_strCostCategory() });
			}
		} catch (Exception exception) {
			// TODO Auto-generated catch block
			throwDatabaseException(exception);
		}
		return responseDVO;
	}
	public boolean checkIfEventAvailable(RequestDVO requestDVO) throws ApplicationException{
		List<Map<String,Object>> results = null;
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		int intRevisionCount = 0;
		try{
			results = getJdbcTemplateObject().queryForList(CHECK_IS_EVENT_AVAILABLE, new Object[] {eventDVO.getM_strEventName(), new BigDecimal(eventDVO.getM_nEventRevision())});
			for(Map map : results){
				
				intRevisionCount = Integer.parseInt(map.get("EVENT_COUNT").toString());
				
			}
		} catch (Exception exception) {
			// TODO Auto-generated catch block
			throwDatabaseException(exception);
		}
		
		return intRevisionCount >0 ? true : false;
	}
	public boolean checkIfCostChangeReasonAvailable(RequestDVO requestDVO) throws ApplicationException{
		List<Map<String,Object>> results = null;
		CostChangeReasonDVO costChangeReasonDVO = null;
		String strCostChangeReasonFlag = null; 
		costChangeReasonDVO = (CostChangeReasonDVO) requestDVO.getM_abstractDVO();
		int intRevisionCount = 0;
		try{
			results = getJdbcTemplateObject().queryForList(CHECK_IS_COST_CHANGE_REASON_AVAILABLE,new Object[]{
					costChangeReasonDVO.getM_strEventName(),new BigDecimal(costChangeReasonDVO.getM_nEventRevision()),
					costChangeReasonDVO.getM_strPriority(),costChangeReasonDVO.getM_strCostCategory() });
			for(Map map : results){
				
				intRevisionCount = Integer.parseInt(map.get("EVENT_COUNT").toString());
				
			}
		} catch (Exception exception) {
			// TODO Auto-generated catch block
			throwDatabaseException(exception);
		}
		
		return intRevisionCount >0 ? true : false;
	}
	
	public ResponseDVO deleteCostChanges(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		CostChangeReasonDVO costChangeReasonDVO = null;
		String strCostChangeCategChange = null; 
		HashMapDVO hmapDVO = new HashMapDVO();
		hmapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
		costChangeReasonDVO = (CostChangeReasonDVO) hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.COST_CHANGE_DVO);
		strCostChangeCategChange = (String)hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.COST_CATEG_CHANGE_CODE);
		String strActualCostCategCode = "PlanFirm".equals(strCostChangeCategChange)? "PFCC" : "PlanPotential".equals(strCostChangeCategChange)? "PPCC" : "GCC";
		
		try{
				getJdbcTemplateObject().update(DELETE_COST_CHANGES,new Object[]{costChangeReasonDVO.getM_strEventName(),new BigDecimal(costChangeReasonDVO.getM_nEventRevision()),
						new SimpleDateFormat("yyyy-MM-dd").format(costChangeReasonDVO.getM_dateCostBegEffDate()),strActualCostCategCode});
			
		} catch (Exception exception) {
			// TODO Auto-generated catch block
			throwDatabaseException(exception);
		}
		return responseDVO;
	}
	
	public ResponseDVO getEventSecurityCode(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		ListDVO listDVO = new ListDVO();
		List<Map<String,Object>> results = null;
		List activityCodeList = new ArrayList<String>();
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		try{
		results = getJdbcTemplateObject().queryForList(CHECK_EVENT_SECURITY, new Object[] {eventDVO.getM_strEventName(), new BigDecimal(eventDVO.getM_nEventRevision())});
		BigDecimal bdMaxRevision = null;
		for(Map map : results){
			
			activityCodeList.add(map.get("UPD_ACTIVITY_CODE").toString().trim());
			
		}
		listDVO.setList(activityCodeList);
	    responseDVO.setM_abstractDVO(listDVO);
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return responseDVO;
		
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * This method fetches New Model Events for Cost Source - New Model Tab.
	 * @param requestDVO
	 * @return
	 * @throws ApplicationException
	 */
	public List<SourceDVO> getAvailableNewModelEventList(RequestDVO requestDVO) throws ApplicationException{
		List<SourceDVO> availableEventList = new ArrayList<SourceDVO>();
		List<Map<String,Object>> results = null;
		try{
			results = getJdbcTemplateObject().queryForList(replaceSchemaNames(FETCH_NEW_MODEL_EVENTS), new Object[] {});
			if(null!=results){
				SourceDVO sourceDVO;
				int count= 0;
				for(Map map : results){
					//Only Events which have the check box 'Do not include in Event Popup List' unchecked has to be displayed which is denoted by column 'EVENT_VISIBLE_CODE'(1 means checked and 0/null means unchecked)
					if(null==map.get("EVENT_VISIBLE_CODE") || !StringUtils.equals(map.get("EVENT_VISIBLE_CODE").toString(), "1")){
						sourceDVO = new SourceDVO();
						sourceDVO.setM_strPriorEventName(Utility.trimStringValue(((String)map.get("EVENT_NAME"))));
						sourceDVO.setM_strEventDesc(Utility.trimStringValue(((String)map.get("EVENT_DESC"))));
						if(null!=map.get("EVENT_REV_NO"))
							sourceDVO.setM_nPriorEventRevision(Integer.valueOf((map.get("EVENT_REV_NO").toString().trim())));
						sourceDVO.setM_strEventLoaded(Utility.trimStringValue(((String)map.get("EVENT_LOADED"))));
						sourceDVO.setM_nSourceID(count++);
						
						availableEventList.add(sourceDVO);
					}
				}
			}
			
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return availableEventList;
	}
	
	/**
	 * Retrieves latest new model events in E2 stage with loaded/unloaded status
	 * @return
	 * @throws ApplicationException
	 */
	public ResponseDVO getNewModelEventListForE2a(Object params[]) throws ApplicationException {
		
		ResponseDVO responseDVO = new ResponseDVO();
		List<EventDVO> newModelEvents = new ArrayList<EventDVO>();
		List<Map<String,Object>> results = null;
		HashMap hMap = new HashMap();
		
		try{
			results = getJdbcTemplateObject().queryForList(replaceSchemaNames(POPULATE_NEW_MODEL_EVENTS_FOR_E2A));
			
			for(Map map : results){
				//Only Events which have the check box 'Do not include in Event Popup List' unchecked has to be displayed which is denoted by column 'EVENT_VISIBLE_CODE'(1 means checked and 0/null means unchecked)
				if(null==map.get("EVENT_VISIBLE_CODE") || !StringUtils.equals(map.get("EVENT_VISIBLE_CODE").toString(), "1")){
					EventDVO eventDVO = new EventDVO();
					eventDVO.setM_strEventName(Utility.trimStringValue(((String)map.get("EVENT_NAME"))));
					eventDVO.setM_strEventDesc(Utility.trimStringValue(((String)map.get("EVENT_DESC"))));
					BigDecimal rev = ((BigDecimal)map.get("EVENT_REV_NO"));
					eventDVO.setM_nEventRevision((Integer) (rev != null ? rev.intValue() : null));
					eventDVO.setM_strLoaded(Utility.trimStringValue(((String)map.get("EVENT_LOADED"))));
					
					newModelEvents.add(eventDVO);
				}
			}
			hMap.put(ApplicationConstantsIF.HMAP_KEY.E2A_NEW_MODEL_EVENT_DETAILS, newModelEvents);
			HashMapDVO hashMapDVO = new HashMapDVO();
			hashMapDVO.setM_hmpMap(hMap);
			responseDVO.setM_abstractDVO(hashMapDVO);
		} catch(Exception exception){
			throwDatabaseException(exception);
		}
		
		return responseDVO;
	}
	
	/**
	 * Retrieves latest frozen Actual events for which 'Do not include event pop-up list' option is not checked
	 * @return
	 * @throws ApplicationException
	 */
	public ResponseDVO getActualEventListForE2a(Object params[]) throws ApplicationException {
		
		ResponseDVO responseDVO = new ResponseDVO();
		List<EventDVO> actualEvents = new ArrayList<EventDVO>();
		List<Map<String,Object>> results = null;
		HashMap hMap = new HashMap();
		
		try{
			results = getJdbcTemplateObject().queryForList(replaceSchemaNames(POPULATE_ACTUAL_EVENTS_FOR_E2A), params);
			
			for(Map map : results){
				EventDVO eventDVO = new EventDVO();
				eventDVO.setM_strEventName(Utility.trimStringValue(((String)map.get("EVENT_NAME"))));
				eventDVO.setM_strEventDesc(Utility.trimStringValue(((String)map.get("EVENT_DESC"))));
				BigDecimal rev = ((BigDecimal)map.get("EVENT_REV_NO"));
				eventDVO.setM_nEventRevision((Integer) (rev != null ? rev.intValue() : null));
				
				actualEvents.add(eventDVO);
			}
			hMap.put(ApplicationConstantsIF.HMAP_KEY.E2A_ACTUAL_EVENT_DETAILS, actualEvents);
			HashMapDVO hashMapDVO = new HashMapDVO();
			hashMapDVO.setM_hmpMap(hMap);
			responseDVO.setM_abstractDVO(hashMapDVO);
		} catch(Exception exception){
			throwDatabaseException(exception);
		}
		
		return responseDVO;
	}
	
	/**
	 * This method fetches actual event and new model event details for a given 'E2 To Actual Event'
	 * @param requestDVO
	 * @return
	 * @throws ApplicationException
	 */
	public ResponseDVO getE2aEventDetails(RequestDVO requestDVO)  throws ApplicationException{

		logger.debug("\n Entering getE2aEventDetails()");
		
		HashMap hMap = new HashMap();
		EventDVO inDVO = (EventDVO)requestDVO.getM_abstractDVO();
		ResponseDVO responseDVO = new ResponseDVO();
		List<Map<String,Object>> results = null;
		EventDVO actEventDetailsDVO = new EventDVO();
		EventDVO nmEventDetailsDVO = new EventDVO();
		
		try{

			Object[] objSearchParams = null;
			results = null;
			objSearchParams =  new Object[] {inDVO.getM_strEventName().trim(),new BigDecimal(String.valueOf(inDVO.getM_nEventRevision()))};
			
			results = getJdbcTemplateObject().queryForList(FETCH_E2A_EVENT_DETAILS, objSearchParams);
			for(Map map : results){
				if("P".equals(Utility.trimStringValue(((String)map.get("EVENT_SOURCE_CODE"))))){
					actEventDetailsDVO.setM_strEventName(Utility.trimStringValue(((String)map.get("PRIOR_EVENT_NAME"))));
					actEventDetailsDVO.setM_nEventRevision(((BigDecimal)map.get("PRIOR_EVENT_REV_NO")).intValue());
				}else if("C".equals(Utility.trimStringValue(((String)map.get("EVENT_SOURCE_CODE"))))){
					nmEventDetailsDVO.setM_strEventName(Utility.trimStringValue(((String)map.get("PRIOR_EVENT_NAME"))));
					nmEventDetailsDVO.setM_nEventRevision(((BigDecimal)map.get("PRIOR_EVENT_REV_NO")).intValue());
					
					Integer rev = ((BigDecimal)map.get("PRIOR_EVENT_REV_NO")).intValue();
					if(rev == 0){
						if(getJdbcTemplateObject().queryForList(CHECK_LOADED_STATUS, new Object[] {Utility.trimStringValue(((String)map.get("PRIOR_EVENT_NAME"))).trim(),
								rev}).isEmpty()){
							nmEventDetailsDVO.setM_nEventRevision(null);
						} else
							nmEventDetailsDVO.setM_nEventRevision(rev);
					} 
				}
			}
		} catch (Exception exception) {

			throwDatabaseException(exception);
		}
			
		hMap.put(ApplicationConstantsIF.HMAP_KEY.EVENT_DETAILS +"_ACT", actEventDetailsDVO);
		hMap.put(ApplicationConstantsIF.HMAP_KEY.EVENT_DETAILS +"_NM", nmEventDetailsDVO);
		HashMapDVO hashMapDVO = new HashMapDVO();
        hashMapDVO.setM_hmpMap(hMap);
        responseDVO.setM_abstractDVO(hashMapDVO);  

		logger.debug("\n Exiting getE2aEventDetails()");

		return responseDVO;
	}

	
	/**
	 * This method is called for fetching the View Copy BOM list.
	 * Logic for the same:
	 * For April:
	 * April PR should be considered as actuals.
	 * Consider all MODEL_DEV_CODE for which volume exist in April PR and in respect to these MODEL_DEV_CODE pick up all MODEL_TYPE from March Event selected application grid(FCERA1) 
	 * which are not selected in the Selected Application grid of the April Event.
	 * Other Months:
	 * Consider all Model_Dev_Code for which volume exists in April Actual (FCAPU1), and in respect to these Model_Dev_Code pick up all Model_Type from April Event selected application grid(FCERA1) 
	 * which are not selected in the Selected Application grid of the May Event. In Addition to above data carry over the Copy BOM from April Event.
	 */
	public ResponseDVO viewCopyBOMList(RequestDVO requestDVO) throws ApplicationException{

		ResponseDVO responseDVO = new ResponseDVO();
		LinkedHashMap<String,String> requestMap = new LinkedHashMap<String, String>();
		List<RequestedApplicationDVO> applicationList = new ArrayList<RequestedApplicationDVO>();
		List<Map<String,Object>> results = null;
		RequestedApplicationDVO requestedApplicationDVO;
		int dvoID = 0;

		try{
			requestMap = (LinkedHashMap<String,String>) requestDVO.getM_abstractDVO().getObject();
			String modelYear = String.valueOf((Integer.parseInt(requestMap.get("CURRENT_MONTH"))>3 ? Integer.parseInt(requestMap.get("MODEL_YEAR")) : Integer.parseInt(requestMap.get("MODEL_YEAR"))-1));
			
			boolean toAdd = true;
			String eventType = requestMap.get("EVENT_TYPE");
			//plantCodeCondition - pick up prod vol only for HSC plant for PSP events. For ACT events pick up all data except HSC plant.
			String plantCodeCondition = eventType.equals(ApplicationConstantsIF.APP_CONSTANTS.EVENT_TYPES.MPACTUAL.value) ? 
					" AND PLANT_LOC_CODE NOT IN ('"+ApplicationConstantsIF.PLANT_CODE.HSC.value+"','"+ApplicationConstantsIF.PLANT_CODE.HPE_TGT_PLNT_LOC_CODE.value+"','"+ApplicationConstantsIF.PLANT_CODE.HCL.value+"')" :
											(eventType.equals(ApplicationConstantsIF.APP_CONSTANTS.EVENT_TYPES.MPPSP.value) ? 
												" AND PLANT_LOC_CODE IN ('"+ApplicationConstantsIF.PLANT_CODE.HSC.value+"','"+ApplicationConstantsIF.PLANT_CODE.HPE_TGT_PLNT_LOC_CODE.value+"')" :
													eventType.equals(ApplicationConstantsIF.APP_CONSTANTS.EVENT_TYPES.MPMEX.value) ? 
															" AND PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HCL.value+"'" : "");
			
			String tgtPlantCodeCondition = eventType.equals(ApplicationConstantsIF.APP_CONSTANTS.EVENT_TYPES.MPACTUAL.value) ? 
					" AND TGT_PLANT_LOC_CODE NOT IN ('"+ApplicationConstantsIF.PLANT_CODE.HSC.value+"','"+ApplicationConstantsIF.PLANT_CODE.HPE_TGT_PLNT_LOC_CODE.value+"','"+ApplicationConstantsIF.PLANT_CODE.HCL.value+"')" :
											(eventType.equals(ApplicationConstantsIF.APP_CONSTANTS.EVENT_TYPES.MPPSP.value) ? 
													" AND TGT_PLANT_LOC_CODE IN ('"+ApplicationConstantsIF.PLANT_CODE.HSC.value+"','"+ApplicationConstantsIF.PLANT_CODE.HPE_TGT_PLNT_LOC_CODE.value+"')" :
													eventType.equals(ApplicationConstantsIF.APP_CONSTANTS.EVENT_TYPES.MPMEX.value) ?  
															" AND TGT_PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HCL.value+"'" : "");
			/*Code block for April Start*/
			
			if(StringUtils.equals(requestMap.get("CURRENT_MONTH"),"04")){
				List<RequestedApplicationDVO> aprilPreviousVsMonthActualApplicationList = new ArrayList<RequestedApplicationDVO>();
				List<RequestedApplicationDVO> aprilSelectedApplicationList = new ArrayList<RequestedApplicationDVO>();
				String queryAprilStr="";
				queryAprilStr = FETCH_BOM_LIST_APRIL_PREVIOUS_VS_ACTUAL
							.replace("@PLANT_LOC_CODE@", plantCodeCondition)
							.replace("@TGT_PLANT_LOC_CODE@", tgtPlantCodeCondition)
							.replace("@PREVIOUS_MONTH_EVENT@", "'"+requestMap.get("PART_EVENT_SOURCE_EVENT_NAME")+"'")
							.replace("@PREVIOUS_MONTH_EVENT_REV@", "'"+requestMap.get("PART_EVENT_SOURCE_EVENT_REV")+"'")
							.replace("@CURRENT_KI@", "'"+requestMap.get("KI_YEAR")+"'");
				logger.debug("FETCH_BOM_LIST_APRIL_PREVIOUS_VS_ACTUAL " +queryAprilStr);
				logger.debug("plantCodeCondition - "+plantCodeCondition +" tgtPlantCodeCondition - "+tgtPlantCodeCondition+" " +
						" prev month condition - " +requestMap.get("PART_EVENT_SOURCE_EVENT_NAME")+"PART_EVENT_SOURCE_EVENT_REV ="+requestMap.get("PART_EVENT_SOURCE_EVENT_REV")+
						" KI year = "+requestMap.get("KI_YEAR"));
				results = getJdbcTemplateObject().queryForList(queryAprilStr , new Object[] {});
				
				for(Map map : results){
					requestedApplicationDVO = new RequestedApplicationDVO();
					requestedApplicationDVO.setM_nDVOId(dvoID++);
					requestedApplicationDVO.setM_strPlant(Utility.trimStringValue(((String)map.get("TGT_PLANT_LOC_CODE"))));
					requestedApplicationDVO.setM_strModel(Utility.trimStringValue(((String)map.get("TGT_MODEL_DEV_CODE"))));
					requestedApplicationDVO.setM_strMTCType(Utility.trimStringValue(((String)map.get("MTC_TYPE"))));
					requestedApplicationDVO.setM_strMTCOption(Utility.trimStringValue(((String)map.get("MTC_OPTION"))));
					requestedApplicationDVO.setM_strPartColorCode(Utility.trimStringValue(((String)map.get("PART_COLOR_CODE"))));
					requestedApplicationDVO.setM_strEventName(requestMap.get("EVENT_NAME"));
					requestedApplicationDVO.setM_nRevision(Integer.parseInt(requestMap.get("EVENT_REV")));
					aprilPreviousVsMonthActualApplicationList.add(requestedApplicationDVO);
				}
				
				queryAprilStr = FETCH_BOM_LIST_APRIL_CURRENT_MONTH_SELECTED_APP_AS_APRIL
							.replace("@TGT_PLANT_LOC_CODE@", tgtPlantCodeCondition)
							.replace("@CURRENT_MONTH_EVENT@", "'"+requestMap.get("EVENT_NAME")+"'")
							.replace("@CURRENT_MONTH_EVENT_REV@", "'"+requestMap.get("EVENT_REV")+"'");
				logger.debug("FETCH_BOM_LIST_APRIL_CURRENT_MONTH_SELECTED_APP_AS_APRIL " +queryAprilStr);
				logger.debug(" curr month event = "+requestMap.get("EVENT_NAME")+ " event rev = "+requestMap.get("EVENT_REV")+ " " +
						"tgtPlantCodeCondition ="+tgtPlantCodeCondition);
						
				results = getJdbcTemplateObject().queryForList(queryAprilStr , new Object[] {});
				
				for(Map map : results){
					requestedApplicationDVO = new RequestedApplicationDVO();
					requestedApplicationDVO.setM_nDVOId(dvoID++);
					requestedApplicationDVO.setM_strPlant(Utility.trimStringValue(((String)map.get("TGT_PLANT_LOC_CODE"))));
					requestedApplicationDVO.setM_strModel(Utility.trimStringValue(((String)map.get("TGT_MODEL_DEV_CODE"))));
					requestedApplicationDVO.setM_strMTCType(Utility.trimStringValue(((String)map.get("MTC_TYPE"))));
					requestedApplicationDVO.setM_strMTCOption(Utility.trimStringValue(((String)map.get("MTC_OPTION"))));
					requestedApplicationDVO.setM_strPartColorCode(Utility.trimStringValue(((String)map.get("PART_COLOR_CODE"))));
					requestedApplicationDVO.setM_strEventName(requestMap.get("EVENT_NAME"));
					requestedApplicationDVO.setM_nRevision(Integer.parseInt(requestMap.get("EVENT_REV")));
					aprilSelectedApplicationList.add(requestedApplicationDVO);
				}
				
				for(RequestedApplicationDVO reqAppOuterDVO : aprilPreviousVsMonthActualApplicationList){
					
					for(RequestedApplicationDVO reqAppInnerDVO : aprilSelectedApplicationList){
						if(reqAppOuterDVO.getM_strPlant().trim().equalsIgnoreCase(reqAppInnerDVO.getM_strPlant().trim()) 
								&& reqAppOuterDVO.getM_strModel().trim().equalsIgnoreCase(reqAppInnerDVO.getM_strModel().trim()) 
								&& reqAppOuterDVO.getM_strMTCType().trim().equalsIgnoreCase(reqAppInnerDVO.getM_strMTCType().trim()) 
								&& reqAppOuterDVO.getM_strMTCOption().trim().equalsIgnoreCase(reqAppInnerDVO.getM_strMTCOption().trim())){
							toAdd = false;
							break;
						} else {
							toAdd = true;
						}
					}
					if(toAdd){
						applicationList.add(reqAppOuterDVO);
					}
				}
			/*Code block for April Month End*/
			} else {
				/*Code block for Other Months Start*/
				List<RequestedApplicationDVO> otherMonthApplicationList = new ArrayList<RequestedApplicationDVO>();
				List<RequestedApplicationDVO> otherMonthPreviousVsMonthActualApplicationList = new ArrayList<RequestedApplicationDVO>();
				List<RequestedApplicationDVO> otherMonthSelectedApplicationList = new ArrayList<RequestedApplicationDVO>();
				String queryforOtherMonthsStr="";
				
				queryforOtherMonthsStr = //FETCH_BOM_LIST_CURRENT_MONTH_PREVIOUS_VS_ACTUAL
							FETCH_BOM_LIST_CURRENT_MONTH_PREVIOUS
							//.replace("@PLANT_LOC_CODE@", plantCodeCondition)
							.replace("@TGT_PLANT_LOC_CODE@", tgtPlantCodeCondition)
							.replace("@PREVIOUS_MONTH_EVENT@", "'"+requestMap.get("PART_EVENT_SOURCE_EVENT_NAME")+"'")
							.replace("@PREVIOUS_MONTH_EVENT_REV@", "'"+requestMap.get("PART_EVENT_SOURCE_EVENT_REV")+"'");
				logger.debug("FETCH_BOM_LIST_CURRENT_MONTH_PREVIOUS " +queryforOtherMonthsStr);
				logger.debug("PART_EVENT_SOURCE_EVENT_NAME = "+requestMap.get("PART_EVENT_SOURCE_EVENT_NAME")+ " PART_EVENT_SOURCE_EVENT_REV = "+requestMap.get("PART_EVENT_SOURCE_EVENT_REV")+ " " +
						"tgtPlantCodeCondition ="+tgtPlantCodeCondition);
				results = getJdbcTemplateObject().queryForList(queryforOtherMonthsStr , new Object[] {});
				
				for(Map map : results){
					requestedApplicationDVO = new RequestedApplicationDVO();
					requestedApplicationDVO.setM_nDVOId(dvoID++);
					requestedApplicationDVO.setM_strPlant(Utility.trimStringValue(((String)map.get("TGT_PLANT_LOC_CODE"))));
					requestedApplicationDVO.setM_strModel(Utility.trimStringValue(((String)map.get("TGT_MODEL_DEV_CODE"))));
					requestedApplicationDVO.setM_strMTCType(Utility.trimStringValue(((String)map.get("MTC_TYPE"))));
					requestedApplicationDVO.setM_strMTCOption(Utility.trimStringValue(((String)map.get("MTC_OPTION"))));
					requestedApplicationDVO.setM_strPartColorCode(Utility.trimStringValue(((String)map.get("PART_COLOR_CODE"))));
					requestedApplicationDVO.setM_strEventName(requestMap.get("EVENT_NAME"));
					requestedApplicationDVO.setM_nRevision(Integer.parseInt(requestMap.get("EVENT_REV")));
					otherMonthPreviousVsMonthActualApplicationList.add(requestedApplicationDVO);
				}
				
				queryforOtherMonthsStr = FETCH_BOM_LIST_CURRENT_MONTH_SELECTED_APP
								.replace("@TGT_PLANT_LOC_CODE@", tgtPlantCodeCondition)
								.replace("@CURRENT_MONTH_EVENT@", "'"+requestMap.get("EVENT_NAME")+"'")
								.replace("@CURRENT_MONTH_EVENT_REV@", "AND EVENT_REV_NO = '"+requestMap.get("EVENT_REV")+"'");
				logger.debug("FETCH_BOM_LIST_CURRENT_MONTH_SELECTED_APP " +queryforOtherMonthsStr);
				logger.debug("EVENT_NAME = "+requestMap.get("EVENT_NAME")+ " EVENT_REV = "+requestMap.get("EVENT_REV")+ " " +
						"tgtPlantCodeCondition ="+tgtPlantCodeCondition);
				results = getJdbcTemplateObject().queryForList(queryforOtherMonthsStr , new Object[] {});
				
				for(Map map : results){
					requestedApplicationDVO = new RequestedApplicationDVO();
					requestedApplicationDVO.setM_nDVOId(dvoID++);
					requestedApplicationDVO.setM_strPlant(Utility.trimStringValue(((String)map.get("TGT_PLANT_LOC_CODE"))));
					requestedApplicationDVO.setM_strModel(Utility.trimStringValue(((String)map.get("TGT_MODEL_DEV_CODE"))));
					requestedApplicationDVO.setM_strMTCType(Utility.trimStringValue(((String)map.get("MTC_TYPE"))));
					requestedApplicationDVO.setM_strMTCOption(Utility.trimStringValue(((String)map.get("MTC_OPTION"))));
					requestedApplicationDVO.setM_strPartColorCode(Utility.trimStringValue(((String)map.get("PART_COLOR_CODE"))));
					requestedApplicationDVO.setM_strEventName(requestMap.get("EVENT_NAME"));
					requestedApplicationDVO.setM_nRevision(Integer.parseInt(requestMap.get("EVENT_REV")));
					otherMonthSelectedApplicationList.add(requestedApplicationDVO);
				}
				toAdd = true;
				for(RequestedApplicationDVO reqAppOuterDVO : otherMonthPreviousVsMonthActualApplicationList){
					
					for(RequestedApplicationDVO reqAppInnerDVO : otherMonthSelectedApplicationList){
						if(reqAppOuterDVO.getM_strPlant().trim().equalsIgnoreCase(reqAppInnerDVO.getM_strPlant().trim()) 
								&& reqAppOuterDVO.getM_strModel().trim().equalsIgnoreCase(reqAppInnerDVO.getM_strModel().trim()) 
								&& reqAppOuterDVO.getM_strMTCType().trim().equalsIgnoreCase(reqAppInnerDVO.getM_strMTCType().trim()) 
								&& reqAppOuterDVO.getM_strMTCOption().trim().equalsIgnoreCase(reqAppInnerDVO.getM_strMTCOption().trim()) ){
							toAdd = false;
							break;
						} else {
							toAdd = true;
						}
					}
					if(toAdd){
						applicationList.add(reqAppOuterDVO);
					}
				}
				/*Code block for Other Months END*/
			}
			
			HashMap<String, Object> hmpMap = new HashMap<String, Object>();
			hmpMap.put("BOMList", applicationList);
			HashMapDVO hmdvo = new HashMapDVO();
			hmdvo.setM_hmpMap(hmpMap);
			responseDVO.setM_abstractDVO(hmdvo);
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return responseDVO;
	}
	
	public List<RequestedApplicationDVO> getProdVolumeApplicationListForCurrentMonth(String strKiYear, String strModelYear, String strEventName, 
			String strEventRevision, String listOfPreviouMonths, String listOfFutureBudgetMonths, String budgetTiming, 
			String eventType) throws ApplicationException {
		logger.debug("\n Entering method - getProdVolumeApplicationListForKIModelYear() in EventCreationDAO");
		List<Map<String,Object>> results = null;
		List<RequestedApplicationDVO> m_lProdVolumeApplicationListForKIModelYear = new ArrayList<RequestedApplicationDVO>();
		try{
			
			
			
		} catch (Exception exception){
			exception.printStackTrace();
			throwDatabaseException(exception);
		}
		logger.debug("\n Exiting method - getProdVolumeApplicationListForKIModelYear() in EventCreationDAO");
		return m_lProdVolumeApplicationListForKIModelYear;
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2:
	 * This method fetches the Application list(MTOs) from production volume loaded in CART.
	 * @param requestDVO
	 * @return
	 * @throws ApplicationException
	 */
	public List<RequestedApplicationDVO> getProdVolumeApplicationListForKIModelYear(String strKiYear, String strModelYear, String strEventName, 
			String strEventRevision, String strBaseEventName, String strBaseEventRevision, String listOfPreviouMonths, String listOfFutureBudgetMonths, String listOfFutureBudgetMonthsKItoKI, String budgetTiming, 
			String eventType, String previousMonth, String strFilterTgtPlant, String strFilterModelYear, String strFilterModel, 
			String strFilterModelType, String strFilterModelOption, String currentMonth ) throws ApplicationException {
		logger.debug("\n Entering method - getProdVolumeApplicationListForKIModelYear() in EventCreationDAO");
		List<Map<String,Object>> results = null;
		List<Map<String,Object>> results1 = null;
		List<RequestedApplicationDVO> m_lProdVolumeApplicationListForKIModelYear = new ArrayList<RequestedApplicationDVO>();
		String nextMonth = String.valueOf(Integer.parseInt(currentMonth)+1);
		String prevMonth = String.valueOf(Integer.parseInt(currentMonth)-1);
		//INC0860369 - start
		if (listOfFutureBudgetMonthsKItoKI.equalsIgnoreCase(""))
			listOfFutureBudgetMonthsKItoKI="0";
		if(nextMonth.equals("4"))nextMonth="0";
		//INC0860369- end
		int dvoID = 0;
		try{
			//plantCodeCondition - pick up prod vol only HSC plant for PSP events. For ACT events pick up all data except HSC plant.
// REM BEG CPT-846			
// REM END CPT-846	

			
			// BEG CPT-846  ####use event name rather than type since MEX type may not be valid! AUT or ACT,PSP,MEX  #####
			// Expected events: YYYYMMPPP,##KIEEEPPP,###KIEEEPPP (regardless of revision suffix[if any]) 
			String plantCodeCondition = ""; // default is no filter
			strEventName = strEventName.toUpperCase().trim();
			if(strEventName.matches(".{6,8}ACT.*|.{6,8}AUT.*")) {  /** ~ MPACTUAL **/
				// Strip out MEX locs too if we are stripping out PSP Locs
				plantCodeCondition = " AND PLANT_LOC_CODE != '" + ApplicationConstantsIF.PLANT_CODE.HSC.value + "'" + 
									 " AND PLANT_LOC_CODE != '" + ApplicationConstantsIF.PLANT_CODE.HPE_TGT_PLNT_LOC_CODE.value + "'" +
						             " AND PLANT_LOC_CODE != '" + ApplicationConstantsIF.PLANT_CODE.HDM.value + "'" + 
								     " AND PLANT_LOC_CODE != '" + ApplicationConstantsIF.PLANT_CODE.HCL.value + "'";
			}
			else if(strEventName.matches(".{6,8}PSP.*")) {   /** ~ MPPSP **/
				//plantCodeCondition = " AND PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HSC.value+"'" ;
				plantCodeCondition = " AND (PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HSC.value + 
	                    "' OR PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HPE_TGT_PLNT_LOC_CODE.value + "')" ;
			}
			else if(strEventName.matches(".{6,8}MEX.*")) {    /** ~ MPMEX **/
				plantCodeCondition = " AND (PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HDM.value + 
						                    "' OR PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HCL.value + "')" ;
			}
			// END CPT-846
			
			String searchFilters = (Utility.isStringNullOrEmpty(strFilterTgtPlant) ? "" : " AND PLANT_LOC_CODE = '"+strFilterTgtPlant+"'")
									+(Utility.isStringNullOrEmpty(strFilterModelYear) ? "" : " AND MODEL_YEAR = '"+strFilterModelYear+"'")
									+(Utility.isStringNullOrEmpty(strFilterModel) ? "" : " AND MODEL_DEV_CODE = '"+strFilterModel+"'")
									+(Utility.isStringNullOrEmpty(strFilterModelType) ? "" : " AND MODEL_TYPE = '"+strFilterModelType+"'")
									+(Utility.isStringNullOrEmpty(strFilterModelOption) ? "" : " AND MTC_OPTION = '"+strFilterModelOption+"'");
			
			/* Code Block to fetch list of Applications from production volume.
			 * FETCH_ACT_PROD_VOL_APPLICATION +plantCodeCondition - to fetch actual prod vol application which has volume.
			 * FETCH_ACT_PROD_VOL_APPLICATION_CURRENT_MONTH - condition to check which application has actual vol in current month(previousMonth - as actual in current month comes for previous month.) then respective to these Target model dev code fetch applications in the same KI and the same Target model dev code fetched in the sub-query.
			 * FETCH_BUG_PROD_VOL_APPLICATION + plantCodeCondition - to fetch budget prod vol application which has volume.
			 * FETCH_ACT_PR_PROD_VOL_APPLICATION_CURRENT_MONTH - condition to check which application has actual vol(PR for april should be considered as actual) in current month(previousMonth - as actual in current month comes for previous month.) then respective to these Target model dev code fetch applications in the same KI and the same Target model dev code fetched in the sub-query.   
			 */
			//If condition added for - in case current ACT/PSP event is for 04(April) then Actual not present as actual is not present as my KI year changes, hence instead consider PR budget data.
			if(listOfPreviouMonths!=null && !listOfPreviouMonths.isEmpty() && !(listOfPreviouMonths=="")){
				
				String query = " SELECT DISTINCT PLANT_LOC_CODE, MODEL_DEV_CODE,  MODEL_TYPE, MTC_OPTION, PART_COLOR_CODE FROM ( ("
								+ FETCH_ACT_PROD_VOL_APPLICATION +plantCodeCondition + FETCH_BUD_PROD_VOL_APPLICATION_CURRENT_MONTH//FETCH_ACT_PROD_VOL_APPLICATION_CURRENT_MONTH //changed to budget as budget needs to be considered for getting Models from current month
								+ searchFilters +
								" UNION " + FETCH_BUG_PROD_VOL_APPLICATION + plantCodeCondition + FETCH_BUD_PROD_VOL_APPLICATION_CURRENT_MONTH//FETCH_ACT_PROD_VOL_APPLICATION_CURRENT_MONTH //changed to budget as budget needs to be considered for getting Models from current month 
								+ searchFilters +
								" UNION " + FETCH_FUTURE_MONTH_BUG_PROD_VOL_APPLICATION + " UNION " 
								+ FETCH_BASE_EVENT_BUG_PROD_VOL_APPLICATION + " ) UNION ( "
								+ FETCH_ACT_PROD_VOL_APPLICATION_BASE_EVENT_MTO + FETCH_ACT_PROD_VOL_APPLICATION +plantCodeCondition + FETCH_BUD_PROD_VOL_APPLICATION_CURRENT_MONTH//FETCH_ACT_PROD_VOL_APPLICATION_CURRENT_MONTH //changed to budget as budget needs to be considered for getting Models from current month
								+ searchFilters +
								" UNION " + FETCH_BUG_PROD_VOL_APPLICATION + plantCodeCondition + FETCH_BUD_PROD_VOL_APPLICATION_CURRENT_MONTH//FETCH_ACT_PROD_VOL_APPLICATION_CURRENT_MONTH //changed to budget as budget needs to be considered for getting Models from current month 
								+ searchFilters + ")))A";
				
				results = getJdbcTemplateObject().queryForList(replaceSchemaNames(query.replace("--MONTH--", listOfPreviouMonths).replace("--BUDGETMONTH--", listOfFutureBudgetMonths)
						.replace("--KIFUTUREBUDGETMONTH--", listOfFutureBudgetMonthsKItoKI).replace("--PREVIOUSMONTHONLY--", previousMonth)),
						new Object[] {strKiYear, strKiYear, currentMonth , budgetTiming, strKiYear, budgetTiming, strKiYear, currentMonth, budgetTiming, strKiYear, budgetTiming, 
					nextMonth,	strKiYear, currentMonth, budgetTiming, strBaseEventName, strBaseEventRevision, strBaseEventName, strBaseEventRevision,strKiYear, currentMonth , budgetTiming,
					strBaseEventName,strBaseEventRevision, strKiYear,nextMonth,budgetTiming, strKiYear, strKiYear, currentMonth , budgetTiming, strKiYear, budgetTiming, strKiYear, currentMonth, budgetTiming}
						);
			} else {
				
				String query = FETCH_BUG_PROD_VOL_APPLICATION + plantCodeCondition + FETCH_ACT_PR_PROD_VOL_APPLICATION_CURRENT_MONTH + searchFilters;
				results = getJdbcTemplateObject().queryForList(replaceSchemaNames(query.replace("--BUDGETMONTH--", listOfFutureBudgetMonths)),
						new Object[] { strKiYear, budgetTiming, strKiYear, budgetTiming, "04"}
						);
				
				
				//Defect 1784 Enhancement - KI To KI handling
				//Selected App from March (exclude those coming up in April prod vol logic)  and check if these MTO has volume in current KI(PR1 volume) and populate in the prod vol grid
				String searchFiltersKItoKI = (Utility.isStringNullOrEmpty(strFilterTgtPlant) ? "" : " AND TGT_PLANT_LOC_CODE = '"+strFilterTgtPlant+"'")
				+(Utility.isStringNullOrEmpty(strFilterModel) ? "" : " AND TGT_MODEL_DEV_CODE = '"+strFilterModel+"'")
				+(Utility.isStringNullOrEmpty(strFilterModelType) ? "" : " AND MTC_TYPE = '"+strFilterModelType+"'")
				+(Utility.isStringNullOrEmpty(strFilterModelOption) ? "" : " AND MTC_OPTION = '"+strFilterModelOption+"'");

				String searchFiltersKItoKIModelYear = (Utility.isStringNullOrEmpty(strFilterModelYear) ? "" 
						: " JOIN TIX.TIMDL1 MDL ON ERA.TGT_PLANT_LOC_CODE= MDL.TGT_PLANT_LOC_CODE AND MDL.MODEL_YEAR_DATE= '"+strFilterModelYear+"'");
				
				String queryKITOKI = FETCH_KI_TO_KI_CARRYOVER.replace("--MODEL_YEAR_FILTER--", searchFiltersKItoKIModelYear)
												.replace("--SEARCH_FILTERS--", searchFiltersKItoKI)
												.replace("--PROD_VOL_QUERY--", query)
												.replace(", PART_COLOR_CODE", "")
												.replace("--BUDGETMONTH--", listOfFutureBudgetMonths)
												//.replace("--BUDGETMONTH_KITOKI--", listOfFutureBudgetMonthsKItoKI)
												.replace("--PLANT_LOC_CONDITION--", plantCodeCondition);
				
				results.addAll(getJdbcTemplateObject().queryForList(replaceSchemaNames(queryKITOKI),
						new Object[] {strBaseEventName, strBaseEventRevision, strKiYear, budgetTiming, strKiYear, budgetTiming, strKiYear, budgetTiming, "04"}
						));
				
			}
			
			for(Map map : results){
				RequestedApplicationDVO prodVolumeReqAppl = new RequestedApplicationDVO();
				prodVolumeReqAppl.setM_nDVOId(dvoID++);
				prodVolumeReqAppl.setM_strEventName(strEventName);
				prodVolumeReqAppl.setM_nRevision(Integer.parseInt(strEventRevision));
				prodVolumeReqAppl.setM_strPlant(Utility.trimStringValue(((String)map.get("PLANT_LOC_CODE"))));
				prodVolumeReqAppl.setM_strModel(Utility.trimStringValue(((String)map.get("MODEL_DEV_CODE"))));
				prodVolumeReqAppl.setM_strMTCType(Utility.trimStringValue(((String)map.get("MODEL_TYPE"))));
				prodVolumeReqAppl.setM_strMTCOption(Utility.trimStringValue(((String)map.get("MTC_OPTION"))));
				prodVolumeReqAppl.setM_strPartColorCode(Utility.trimStringValue(((String)map.get("PART_COLOR_CODE"))));
				m_lProdVolumeApplicationListForKIModelYear.add(prodVolumeReqAppl);
			}
					
			
			
		}catch (Exception exception){
			exception.printStackTrace();
			throwDatabaseException(exception);
		}
		
		logger.debug("\n Exiting method - getProdVolumeApplicationListForKIModelYear() in EventCreationDAO");
		return m_lProdVolumeApplicationListForKIModelYear;
	}
	

	
	public List<RequestedApplicationDVO> getProdVolumeApplicationListForKIModelYearFromBaseEvent(String strKiYear, String strModelYear, String strEventName, 
			String strEventRevision, String strBaseEventName, String strBaseEventRevision, String listOfPreviouMonths, String listOfFutureBudgetMonths, String listOfFutureBudgetMonthsKItoKI, String budgetTiming, 
			String eventType, String previousMonth, String strFilterTgtPlant, String strFilterModelYear, String strFilterModel, 
			String strFilterModelType, String strFilterModelOption, String currentMonth ) throws ApplicationException {
		logger.debug("\n Entering method - getProdVolumeApplicationListForKIModelYear() in EventCreationDAO");
		List<Map<String,Object>> results = null;
		List<RequestedApplicationDVO> m_lProdVolumeApplicationListForKIModelYear = new ArrayList<RequestedApplicationDVO>();
		int dvoID = 0;
		try{
			//plantCodeCondition - pick up prod vol only HSC plant for PSP events. For ACT events pick up all data except HSC plant.
// REM BEG CPT-846			
// REM END CPT-846
			
			// BEG CPT-846
			String plantCodeCondition = ""; // default is no filter
			strEventName = strEventName.toUpperCase().trim();
			if(strEventName.matches(".{6,8}ACT.*|.{6,8}AUT.*")) { /** ~ MPACTUAL **/
				// Strip out MEX locs too if we are stripping out PSP Locs
				plantCodeCondition = " AND PLANT_LOC_CODE != '" + ApplicationConstantsIF.PLANT_CODE.HSC.value + "'" + 
									 " AND PLANT_LOC_CODE != '" + ApplicationConstantsIF.PLANT_CODE.HPE_TGT_PLNT_LOC_CODE.value + "'" + 
						             " AND PLANT_LOC_CODE != '" + ApplicationConstantsIF.PLANT_CODE.HDM.value + "'" + 
								     " AND PLANT_LOC_CODE != '" + ApplicationConstantsIF.PLANT_CODE.HCL.value + "'";
			}
			else if(strEventName.matches(".{6,8}PSP.*")) {  /** ~ MPPSP **/
				//plantCodeCondition = " AND PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HSC.value+"'" ;
				plantCodeCondition = " AND (PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HSC.value + 
	                    "' OR PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HPE_TGT_PLNT_LOC_CODE.value + "')" ;
			}
			else if(strEventName.matches(".{6,8}MEX.*")) {  /** ~ MPMEX **/
				plantCodeCondition = " AND (PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HDM.value + 
						                    "' OR PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HCL.value + "')" ;
			}	
			// END CPT-846			
			
			String searchFilters = (Utility.isStringNullOrEmpty(strFilterTgtPlant) ? "" : " AND PLANT_LOC_CODE = '"+strFilterTgtPlant+"'")
									+(Utility.isStringNullOrEmpty(strFilterModelYear) ? "" : " AND MODEL_YEAR = '"+strFilterModelYear+"'")
									+(Utility.isStringNullOrEmpty(strFilterModel) ? "" : " AND MODEL_DEV_CODE = '"+strFilterModel+"'")
									+(Utility.isStringNullOrEmpty(strFilterModelType) ? "" : " AND MODEL_TYPE = '"+strFilterModelType+"'")
									+(Utility.isStringNullOrEmpty(strFilterModelOption) ? "" : " AND MTC_OPTION = '"+strFilterModelOption+"'");
			
			/* Code Block to fetch list of Applications from production volume.
			 * FETCH_ACT_PROD_VOL_APPLICATION +plantCodeCondition - to fetch actual prod vol application which has volume.
			 * FETCH_ACT_PROD_VOL_APPLICATION_CURRENT_MONTH - condition to check which application has actual vol in current month(previousMonth - as actual in current month comes for previous month.) then respective to these Target model dev code fetch applications in the same KI and the same Target model dev code fetched in the sub-query.
			 * FETCH_BUG_PROD_VOL_APPLICATION + plantCodeCondition - to fetch budget prod vol application which has volume.
			 * FETCH_ACT_PR_PROD_VOL_APPLICATION_CURRENT_MONTH - condition to check which application has actual vol(PR for april should be considered as actual) in current month(previousMonth - as actual in current month comes for previous month.) then respective to these Target model dev code fetch applications in the same KI and the same Target model dev code fetched in the sub-query.   
			 */
			//If condition added for - in case current ACT/PSP event is for 04(April) then Actual not present as actual is not present as my KI year changes, hence instead consider PR budget data.
			if(listOfPreviouMonths!=null && !listOfPreviouMonths.isEmpty() && !(listOfPreviouMonths=="")){
				
				String query = FETCH_ACT_PROD_VOL_APPLICATION +plantCodeCondition + FETCH_BUD_PROD_VOL_APPLICATION_CURRENT_MONTH//FETCH_ACT_PROD_VOL_APPLICATION_CURRENT_MONTH //changed to budget as budget needs to be considered for getting Models from current month
								+ searchFilters +
								" UNION " + FETCH_BUG_PROD_VOL_APPLICATION + plantCodeCondition + FETCH_BUD_PROD_VOL_APPLICATION_CURRENT_MONTH//FETCH_ACT_PROD_VOL_APPLICATION_CURRENT_MONTH //changed to budget as budget needs to be considered for getting Models from current month 
								+ searchFilters;
				results = getJdbcTemplateObject().queryForList(replaceSchemaNames(query.replace("--MONTH--", listOfPreviouMonths).replace("--BUDGETMONTH--", listOfFutureBudgetMonths)),
						new Object[] {strKiYear, strKiYear, currentMonth , budgetTiming, strKiYear, budgetTiming, strKiYear, currentMonth, budgetTiming}
						);
			} else {
				
				String query = FETCH_BUG_PROD_VOL_APPLICATION + plantCodeCondition + FETCH_ACT_PR_PROD_VOL_APPLICATION_CURRENT_MONTH + searchFilters;
				results = getJdbcTemplateObject().queryForList(replaceSchemaNames(query.replace("--BUDGETMONTH--", listOfFutureBudgetMonths)),
						new Object[] { strKiYear, budgetTiming, strKiYear, budgetTiming, "04"}
						);
				
				
				//Defect 1784 Enhancement - KI To KI handling
				//Selected App from March (exclude those coming up in April prod vol logic)  and check if these MTO has volume in current KI(PR1 volume) and populate in the prod vol grid
				String searchFiltersKItoKI = (Utility.isStringNullOrEmpty(strFilterTgtPlant) ? "" : " AND TGT_PLANT_LOC_CODE = '"+strFilterTgtPlant+"'")
				+(Utility.isStringNullOrEmpty(strFilterModel) ? "" : " AND TGT_MODEL_DEV_CODE = '"+strFilterModel+"'")
				+(Utility.isStringNullOrEmpty(strFilterModelType) ? "" : " AND MTC_TYPE = '"+strFilterModelType+"'")
				+(Utility.isStringNullOrEmpty(strFilterModelOption) ? "" : " AND MTC_OPTION = '"+strFilterModelOption+"'");

				String searchFiltersKItoKIModelYear = (Utility.isStringNullOrEmpty(strFilterModelYear) ? "" 
						: " JOIN TIX.TIMDL1 MDL ON ERA.TGT_PLANT_LOC_CODE= MDL.TGT_PLANT_LOC_CODE AND MDL.MODEL_YEAR_DATE= '"+strFilterModelYear+"'");
				
				String queryKITOKI = FETCH_KI_TO_KI_CARRYOVER.replace("--MODEL_YEAR_FILTER--", searchFiltersKItoKIModelYear)
												.replace("--SEARCH_FILTERS--", searchFiltersKItoKI)
												.replace("--PROD_VOL_QUERY--", query)
												.replace(", PART_COLOR_CODE", "")
												.replace("--BUDGETMONTH--", listOfFutureBudgetMonths)
												//.replace("--BUDGETMONTH_KITOKI--", listOfFutureBudgetMonthsKItoKI)
												.replace("--PLANT_LOC_CONDITION--", plantCodeCondition);
				
				results.addAll(getJdbcTemplateObject().queryForList(replaceSchemaNames(queryKITOKI),
						new Object[] {strBaseEventName, strBaseEventRevision, strKiYear, budgetTiming, strKiYear, budgetTiming, strKiYear, budgetTiming, "04"}
						));
				
			}
			
			for(Map map : results){
				RequestedApplicationDVO prodVolumeReqAppl = new RequestedApplicationDVO();
				prodVolumeReqAppl.setM_nDVOId(dvoID++);
				prodVolumeReqAppl.setM_strEventName(strEventName);
				prodVolumeReqAppl.setM_nRevision(Integer.parseInt(strEventRevision));
				prodVolumeReqAppl.setM_strPlant(Utility.trimStringValue(((String)map.get("PLANT_LOC_CODE"))));
				prodVolumeReqAppl.setM_strModel(Utility.trimStringValue(((String)map.get("MODEL_DEV_CODE"))));
				prodVolumeReqAppl.setM_strMTCType(Utility.trimStringValue(((String)map.get("MODEL_TYPE"))));
				prodVolumeReqAppl.setM_strMTCOption(Utility.trimStringValue(((String)map.get("MTC_OPTION"))));
				prodVolumeReqAppl.setM_strPartColorCode(Utility.trimStringValue(((String)map.get("PART_COLOR_CODE"))));
				m_lProdVolumeApplicationListForKIModelYear.add(prodVolumeReqAppl);
			}
		}catch (Exception exception){
			exception.printStackTrace();
			throwDatabaseException(exception);
		}
		
		logger.debug("\n Exiting method - getProdVolumeApplicationListForKIModelYear() in EventCreationDAO");
		return m_lProdVolumeApplicationListForKIModelYear;
	}
	

	
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2:
	 * This method fetches the Application list(MTOs) from production volume loaded in CART respective to the current event.
	 * @param requestDVO
	 * @return
	 * @throws ApplicationException
	 */
	public List<RequestedApplicationDVO> getProdVolumeApplicationListForCurrMonth(String strKiYear, String strModelYear, String strPreviousMonth, 
			String strEventName, String strEventRevision, String eventType, String listOfFutureBudgetMonths, String budgetTiming) throws ApplicationException {
		logger.debug("\n Entering method - getProdVolumeApplicationListForCurrMonth() in EventCreationDAO");
		
		List<RequestedApplicationDVO> m_lActualProdVolApplListCurrMonth = new ArrayList<RequestedApplicationDVO>();
		List<Map<String,Object>> results = null;
		int dvoID = 0;
		try{
			//plantCodeCondition - pick up prod vol only for HSC plant for PSP events. For ACT events pick up all data except HSC plant.
// REM BEG CPT-846			
// REM END CPT-846
				
			// BEG CPT-846
			String plantCodeCondition = ""; // default is no filter
			if(strEventName.matches(".{6,8}ACT.*|.{6,8}AUT.*")) { 
				// Strip out MEX locs too if we are stripping out PSP Locs
				plantCodeCondition = " AND PLANT_LOC_CODE != '" + ApplicationConstantsIF.PLANT_CODE.HSC.value + "'" + 
									 " AND PLANT_LOC_CODE != '" + ApplicationConstantsIF.PLANT_CODE.HPE_TGT_PLNT_LOC_CODE.value + "'" + 
						             " AND PLANT_LOC_CODE != '" + ApplicationConstantsIF.PLANT_CODE.HDM.value + "'" + 
								     " AND PLANT_LOC_CODE != '" + ApplicationConstantsIF.PLANT_CODE.HCL.value + "'";
			}
			else if(strEventName.matches(".{6,8}PSP.*")) {   
				//plantCodeCondition = " AND PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HSC.value+"'" ;
				plantCodeCondition = " AND (PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HSC.value + 
	                    "' OR PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HPE_TGT_PLNT_LOC_CODE.value + "')" ;
			}
			else if(strEventName.matches(".{6,8}MEX.*")) {  
				plantCodeCondition = " AND (PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HDM.value + 
						                    "' OR PLANT_LOC_CODE = '" + ApplicationConstantsIF.PLANT_CODE.HCL.value + "')" ;
			}	
			// END CPT-846				
			
			//if condition in order to consider PR-April budget data as actual and then compare with the previous months selected Applications
			//As we do not have actual for 03 in April according to business logic.
			if(strPreviousMonth.equals("03")){
				results = getJdbcTemplateObject().queryForList(replaceSchemaNames((FETCH_BUG_PROD_VOL_APPLICATION +plantCodeCondition).replace("--BUDGETMONTH--", "04")),
						new Object[] { strKiYear, budgetTiming}
						);
			} else {
				//previousMonth - as actual in current month comes for previous month.
				results = getJdbcTemplateObject().queryForList((FETCH_ACT_PROD_VOL_APPLICATION_CURR_MONTH +plantCodeCondition),
						new Object[] {strKiYear, strPreviousMonth}
						);
			}
			
			for(Map map : results){
				RequestedApplicationDVO prodVolumeReqAppl = new RequestedApplicationDVO();
				prodVolumeReqAppl.setM_nDVOId(dvoID++);
				prodVolumeReqAppl.setM_strEventName(strEventName);
				prodVolumeReqAppl.setM_nRevision(Integer.parseInt(strEventRevision));
				prodVolumeReqAppl.setM_strPlant(Utility.trimStringValue(((String)map.get("PLANT_LOC_CODE"))));
				prodVolumeReqAppl.setM_strModel(Utility.trimStringValue(((String)map.get("MODEL_DEV_CODE"))));
				prodVolumeReqAppl.setM_strMTCType(Utility.trimStringValue(((String)map.get("MODEL_TYPE"))));
				prodVolumeReqAppl.setM_strMTCOption(Utility.trimStringValue(((String)map.get("MTC_OPTION"))));
				prodVolumeReqAppl.setM_strPartColorCode(Utility.trimStringValue(((String)map.get("PART_COLOR_CODE"))));
				m_lActualProdVolApplListCurrMonth.add(prodVolumeReqAppl);
			}
		}catch (Exception exception){
			exception.printStackTrace();
			throwDatabaseException(exception);
		}
		
		logger.debug("\n Exiting method - getProdVolumeApplicationListForCurrMonth() in EventCreationDAO");
		return m_lActualProdVolApplListCurrMonth;
	}
	/**
	 * Project Id: PR03601 CART 2 Phase 2:
	 * This method fetches the Application list(MTOs) selected in the previous event to the current event being created.
	 * @param requestDVO
	 * @return
	 * @throws ApplicationException
	 */
	public List<RequestedApplicationDVO> getSelectedApplicationListInPreviousEvent(String strPreviousEventName, String strEventName, String strEventRevision) throws ApplicationException {
		logger.debug("\n Exiting method - getSelectedApplicationListInPreviousEvent() in EventCreationDAO");
		
		List<RequestedApplicationDVO> m_lApplSelectedListInPreviousEvent = new ArrayList<RequestedApplicationDVO>();
		List<Map<String,Object>> results = null;
		int dvoID = 0;
		try{
			results = getJdbcTemplateObject().queryForList(replaceSchemaNames(FETCH_PREVIOS_ACT_EVENT_SELECTED_APPLICATION),
					new Object[] {strPreviousEventName, strPreviousEventName}		
			);
			
			for(Map map : results){
				RequestedApplicationDVO prodVolumeReqAppl = new RequestedApplicationDVO();
				prodVolumeReqAppl.setM_nDVOId(dvoID++);
				prodVolumeReqAppl.setM_strEventName(strEventName);
				prodVolumeReqAppl.setM_nRevision(Integer.parseInt(strEventRevision));
				prodVolumeReqAppl.setM_strPlant(Utility.trimStringValue(((String)map.get("TGT_PLANT_LOC_CODE"))));
				prodVolumeReqAppl.setM_strModel(Utility.trimStringValue(((String)map.get("TGT_MODEL_DEV_CODE"))));
				prodVolumeReqAppl.setM_strMTCType(Utility.trimStringValue(((String)map.get("MTC_TYPE"))));
				prodVolumeReqAppl.setM_strMTCOption(Utility.trimStringValue(((String)map.get("MTC_OPTION"))));
				prodVolumeReqAppl.setM_strPartColorCode(Utility.trimStringValue(((String)map.get("PART_COLOR_CODE"))));
				m_lApplSelectedListInPreviousEvent.add(prodVolumeReqAppl);
			}

		}catch (Exception exception){
			exception.printStackTrace();
			throwDatabaseException(exception);
		}
		
		logger.debug("\n Exiting method - getSelectedApplicationListInPreviousEvent() in EventCreationDAO");
		return m_lApplSelectedListInPreviousEvent;
	}
	
	
	public ResponseDVO addPartCostSourceForIPS(RequestDVO requestDVO) throws ApplicationException{
		HashMap<String, Object> hmpMap = new HashMap<String, Object>();
		hmpMap=((HashMapDVO)requestDVO.getM_abstractDVO()).getM_hmpMap();
		responseDVO=new ResponseDVO();
		
		SourceDVO selectedMonthlyEventPartSource=(SourceDVO) hmpMap.get("selectedMonthlyEventPartSource");
		SourceDVO selectedIPSEventPartSource=(SourceDVO) hmpMap.get("selectedIPSEventPartSource");;
		
		
		
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		boolean b_RecordAlreadyExist = false;
		boolean b_PartSourceActualEventAlreadyExist = false;
		boolean b_CostSourceActualEventAlreadyExist = false;
		boolean b_PartSourceIPSEventAlreadyExist = false;
		boolean b_CostSourceIPSEventAlreadyExist = false;
		try{
			if(null != requestDVO.getM_userInfoDVO())
				userInfoDVO = requestDVO.getM_userInfoDVO();
			//Delete if any Previous data exists for the event to be modified
			getJdbcTemplateObject().update(DELETE_EXISTING_PRIOR_EVENT_FOR_IPS,new Object[]{
					selectedMonthlyEventPartSource.getM_strEventName(),new BigDecimal(selectedMonthlyEventPartSource.getM_nEventRevision()),
					1 });
			b_PartSourceActualEventAlreadyExist=checkAddSource(selectedMonthlyEventPartSource, userInfoDVO.getM_strUserLogonId());
			selectedMonthlyEventPartSource.setM_strEventSourceCode("C");//C (P) for cost source Actual Event
			b_CostSourceActualEventAlreadyExist=checkAddSource(selectedMonthlyEventPartSource, userInfoDVO.getM_strUserLogonId());
			if(selectedIPSEventPartSource!=null){
				b_PartSourceIPSEventAlreadyExist=checkAddSource(selectedIPSEventPartSource, userInfoDVO.getM_strUserLogonId());
				selectedIPSEventPartSource.setM_strEventSourceCode("E");//E (S) for cost source IPS Event
				b_CostSourceIPSEventAlreadyExist=checkAddSource(selectedIPSEventPartSource, userInfoDVO.getM_strUserLogonId());
			}else{
				b_PartSourceIPSEventAlreadyExist=false;
				b_CostSourceIPSEventAlreadyExist=false;
			}
			
			HashMap<String, Boolean> hmpMapOut = new HashMap<String, Boolean>();
			hmpMapOut.put("b_PartSourceActualEventAlreadyExist", b_PartSourceActualEventAlreadyExist);
			hmpMapOut.put("b_CostSourceActualEventAlreadyExist", b_CostSourceActualEventAlreadyExist);
			hmpMapOut.put("b_PartSourceIPSEventAlreadyExist", b_PartSourceIPSEventAlreadyExist);
			hmpMapOut.put("b_CostSourceIPSEventAlreadyExist", b_CostSourceIPSEventAlreadyExist);
			HashMapDVO hmdvo = new HashMapDVO();
			hmdvo.setM_hmpMap(hmpMapOut);
			responseDVO.setM_abstractDVO(hmdvo);
			
		}catch (Exception exception) {
			throwDatabaseException(exception);
		}
		return responseDVO;
	}
	
	public boolean checkAddSource(SourceDVO sourceDVO,String userLoginId)throws ApplicationException{
		boolean b_RecordAlreadyExist = false;
		List<Map<String,Object>> results = null;
		try{
			//Check if Part Source Actual Event already exists if so do not add
			results = getJdbcTemplateObject().queryForList(CHECK_SOURCE_EXIST,new Object[]{sourceDVO.getM_strEventName(), sourceDVO.getM_nEventRevision() 
					, sourceDVO.getM_strPriorEventName(), sourceDVO.getM_nPriorEventRevision()
					, sourceDVO.getM_strEventSourceCode(), sourceDVO.getM_nSeqNumber()});
			
			if(results==null || results.size()==0){
				getJdbcTemplateObject().update(ADD_NEW_SOURCE,new Object[]{sourceDVO.getM_strEventName(), sourceDVO.getM_nEventRevision(),
						sourceDVO.getM_strEventSourceCode(), sourceDVO.getM_nSeqNumber(), sourceDVO.getM_strPriorEventName(),
						sourceDVO.getM_nPriorEventRevision(),sourceDVO.getM_strPriorCostCatCode(), userLoginId});
			} else {
				b_RecordAlreadyExist = true;
			}
		}catch (Exception exception) {
			throwDatabaseException(exception);
		}
		return b_RecordAlreadyExist;
		
	}

	
	/**
	 * Project Id: PR03601 CART 2.
	 * Returns Daily Cost Load Date.
	 * @param priorEventName
	 * @param priorEventRevNo
	 * @return
	 * @throws ApplicationException
	 */
	public String populateDailyCostLoadDate(String priorEventName, int priorEventRevNo) throws ApplicationException{
		String dailyCostLoadDateStr=null;
		try{
			List<Map<String,Object>> results = null;
			Date dailyCostLoadDate = null;
			results = getJdbcTemplateObject().queryForList(FETCH_DAILY_COST_LOAD_DATE, new Object[] {priorEventName, priorEventRevNo});
			if(null!=results && !results.isEmpty()){
				dailyCostLoadDate = (Date) results.get(0).get("DAILY_COST_LOAD_DATE");
			}
			dailyCostLoadDateStr = Utility.convertFromUtilDateToStr(dailyCostLoadDate ,"yyyy-MM-dd HH:mm:ss");
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return dailyCostLoadDateStr;
	}
	
	public boolean createBIMEvent(RequestDVO requestDVO) throws ApplicationException{
		boolean isSuccess = false;
		int result = 0;
		Object[] paramArray = null;
		try{
		eventDVO = (EventDVO) requestDVO.getM_abstractDVO();
		UserInfoDVO userInfoDVO = new UserInfoDVO();
		if(null != requestDVO.getM_userInfoDVO())
			userInfoDVO = requestDVO.getM_userInfoDVO();
		paramArray = new Object[]{eventDVO.getM_strEventName() , eventDVO.getM_nEventRevision(),
						 userInfoDVO.getM_strUserLogonId()};

		result = getJdbcTemplateObject().update(EventCreationSQLIF.ADD_BIM_EVENT_DETAILS , paramArray);
		if(result > 0){
			isSuccess = true;
		}
		}catch(Exception exception){
			throwDatabaseException(exception);
		}
		return isSuccess;
	}
	
	public boolean validateBIMEventName(String eventName) throws ApplicationException{
		boolean isSuccess = true;
		Object[] paramArray = null;
		try{
			paramArray = new Object[]{eventName};
			List<Map<String,Object>> result = null;
			result = getJdbcTemplateObject().queryForList(EventCreationSQLIF.CHECK_BIM_EVENT , paramArray);
			if(null!=result && !result.isEmpty()){
				isSuccess = false;
			}
			}catch(Exception exception){
				throwDatabaseException(exception);
			}
		return isSuccess;
	}
}

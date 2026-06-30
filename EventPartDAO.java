/**
 * 
 */
package com.honda.cart2.dataaccess.eventprocessing;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager; import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import com.honda.cart2.common.dataaccess.DAOHelper;
import com.honda.cart2.common.dvo.AbstractDVO;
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

/**
 * @author VCC49890
 *
 */
@Component
public class EventPartDAO extends DAOHelper implements EventProcessingSQLIF{
	private String CLASS_NAME = EventPartDAO.class.getName();
    private ResponseDVO responseDVO = null;
    private EventPartDVO eventPartDVO = null;
    private UserInfoDVO userInfoDVO;
    private String returnCode = null;
    private String returnMessage = null;
    private Logger logger = LogManager.getLogger(EventPartDAO.class);
    
    
	public ResponseDVO findEventPartList(RequestDVO requestDVO) throws ApplicationException{
		
		String location = CLASS_NAME + ".findEventPartList()";
		logger.debug("Entered : " + location);
		
		Connection connection = null;
        CallableStatement callableSt = null;
        ResultSet rs = null;
        
        String returnMessage = null;
        responseDVO = new ResponseDVO();
        HashMapDVO hMapDVO = new HashMapDVO(); 
        ArrayList arlEventPartList = new ArrayList();
        HashMap<String , Boolean> checkFlagMap =  new HashMap<String, Boolean>();
        HashMap<String , Object> finalMap = new HashMap<String, Object>();
        
        boolean a=true;
        
        try{
        	if(null != requestDVO ) {
        		if(null != requestDVO.getM_userInfoDVO())
        			userInfoDVO = requestDVO.getM_userInfoDVO();
        		if(null != requestDVO.getM_abstractDVO())
        			eventPartDVO = (EventPartDVO)requestDVO.getM_abstractDVO();
        	}
        	checkFlagMap = freezeCheck(eventPartDVO);
        	//need to get Model,Grade,MT/AT,IsSupply
        	//need to add Is supply in search criteria
        	final String procedureCall = replaceSchemaNames("{call --PROC_SCHEMA--.FCS623P(?, ?, ?, ?, ?,     ?, ?, ?, ?, ?,    ?, ?, ?, ?, ?,   ?, ?)}");
            connection = getJdbcTemplateObject().getDataSource().getConnection();

            callableSt = connection.prepareCall(procedureCall);
            callableSt.setString(1, eventPartDVO.getM_strEventName());
            callableSt.setInt(2, eventPartDVO.getM_intRevNum());
            callableSt.setString(3, eventPartDVO.getM_strPartNumber());
            callableSt.setString(4, eventPartDVO.getM_strSupplierNo());
            callableSt.setString(5, eventPartDVO.getM_strRptCurr());
            callableSt.setString(6, eventPartDVO.getM_strPmtCurr());
            callableSt.setString(7, eventPartDVO.getM_strProcGroup());
            callableSt.setString(8, eventPartDVO.getM_strCarryExcl());
            callableSt.setString(9, eventPartDVO.getM_strPlantCode()); 
            callableSt.setString(10, eventPartDVO.getM_strPartSectCode());
            callableSt.setString(11, (eventPartDVO.isM_boolViewAppsFlag() ? "Y" : "N"));
            callableSt.setString(12, (eventPartDVO.isM_boolViewCostFlag() ? "Y" : "N"));
            callableSt.setString(13, (eventPartDVO.isM_boolViewInvestFlag() ? "Y" : "N"));
            callableSt.setString(14, "FCEPMS1");
            callableSt.setString(15, userInfoDVO.getM_strUserLogonId()); 
            callableSt.registerOutParameter(16, Types.VARCHAR);
            callableSt.registerOutParameter(17, Types.VARCHAR);
            boolean results = false;
            results = callableSt.execute();
            returnMessage = callableSt.getString(17);
            EventPartDVO eventPartDetailDVO =  null;
			int rscount = -1;
			int rowKeyId = 1;
		    do {
		       if (results) {
		    	  rs = callableSt.getResultSet();
		          while(rs.next()) {
		        	  eventPartDetailDVO = new EventPartDVO();
		        	  eventPartDetailDVO.setM_nRowKeyId(rowKeyId++);
		        	  eventPartDetailDVO.setM_strEventDesc(eventPartDVO.getM_strEventDesc());
		        	  eventPartDetailDVO.setM_strEventType(eventPartDVO.getM_strEventType());
		        	  eventPartDetailDVO.setM_strEventName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(1))));
		        	  eventPartDetailDVO.setM_intRevNum(rs.getInt(2));
		        	  eventPartDetailDVO.setM_strPartNumber(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(3))));
		        	  eventPartDetailDVO.setM_strPartColor(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(4))));
		        	  eventPartDetailDVO.setM_strPartName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(11))));
		        	  eventPartDetailDVO.setM_strSupplierNo(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(5))));
		        	  eventPartDetailDVO.setM_strSupplierName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(12))));
		        	  eventPartDetailDVO.setM_strProcGroup(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(8))));
		        	  eventPartDetailDVO.setM_strCarryExcl(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(7))));
		        	  eventPartDetailDVO.setM_strDCLevel(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(6))));
		        	  eventPartDetailDVO.setM_strRptCurr(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(9))));
		        	  eventPartDetailDVO.setM_strPmtCurr(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(10))));
		        	  
		        	  

		        	  
		        	  arlEventPartList.add(eventPartDetailDVO);
	              }
		          rs.close();
		          break;
		       } else {
		    	   rscount = callableSt.getUpdateCount();
		       }
		       results = callableSt.getMoreResults();
		    } while (results || rscount != -1);
		    
		    finalMap.put(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE, returnMessage);
		    finalMap.put(ApplicationConstantsIF.HMAP_KEY.FREEZE_CHECK_FLAGS, checkFlagMap);
		    finalMap.put(ApplicationConstantsIF.HMAP_KEY.EVENT_PART_LIST, arlEventPartList);
		    hMapDVO.setM_hmpMap(finalMap);
        } catch (SQLException e) {
    	   throwDatabaseException(e);
        } finally {
    	   cleanUp(connection , callableSt , rs , location);
        }
        responseDVO.setM_abstractDVO(hMapDVO);
	    logger.debug("Exiting : " + location);
        return responseDVO;
	}
	
	private HashMap<String, Boolean> freezeCheck(EventPartDVO eventPartDVO)  {
		String location = CLASS_NAME + ".freezeCheck()";
		logger.debug("Entered : " + location);
		HashMap<String , Boolean> checkFlagMap =  new HashMap<String, Boolean>();
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		String scode = null;
		if(null != eventPartDVO){
			if(null != eventPartDVO.getM_strEventName() && !eventPartDVO.getM_strEventName().trim().isEmpty()){
				resultList = getJdbcTemplateObject().queryForList(FREEZE_CODE_CHECK , new Object[]{eventPartDVO.getM_strEventName() , eventPartDVO.getM_intRevNum()});  
				for(Map<String , Object> result : resultList){
					scode = String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.UPD_ACTIVITY_CODE_COLUMN));
					if(null != scode){
						scode = Utility.trimStringValue(scode);
						if("EE".equalsIgnoreCase(scode)){
							checkFlagMap.put(ApplicationConstantsIF.HMAP_KEY.ENTIRE_EVENT_FLAG, true);
						} else if("AI".equalsIgnoreCase(scode)){
							checkFlagMap.put(ApplicationConstantsIF.HMAP_KEY.ALL_INV_FLAG, true);
						} else if("AP".equalsIgnoreCase(scode)){
							checkFlagMap.put(ApplicationConstantsIF.HMAP_KEY.ALL_APP_FLAG, true);
						} else if("BC".equalsIgnoreCase(scode)){
							checkFlagMap.put(ApplicationConstantsIF.HMAP_KEY.BASE_COST_FLAG, true);
						} else if("CHI".equalsIgnoreCase(scode)){
							checkFlagMap.put(ApplicationConstantsIF.HMAP_KEY.COM_HAM_INV_FLAG, true);
						} else if("DC".equalsIgnoreCase(scode)){
							checkFlagMap.put(ApplicationConstantsIF.HMAP_KEY.DRAW_COST_FLAG, true);
						} else if("EHI".equalsIgnoreCase(scode)){
							checkFlagMap.put(ApplicationConstantsIF.HMAP_KEY.EXCL_HAM_INV_FLAG, true);
						} else if("ESI".equalsIgnoreCase(scode)){
							checkFlagMap.put(ApplicationConstantsIF.HMAP_KEY.EXCL_SUPL_INV_FLAG, true);
						} else if("F".equalsIgnoreCase(scode)){
							checkFlagMap.put(ApplicationConstantsIF.HMAP_KEY.FEATURE_FLAG, true);
						} else if("SC".equalsIgnoreCase(scode)){
							checkFlagMap.put(ApplicationConstantsIF.HMAP_KEY.ALL_SUP_COST_FLAG, true);
						} else if("TC".equalsIgnoreCase(scode)){
							checkFlagMap.put(ApplicationConstantsIF.HMAP_KEY.TGT_COST_FLAG, true);
						}
					}
				}
			}
		}
		logger.debug("Exiting : " + location);
		return checkFlagMap;
	}

	public ResponseDVO updateEventPartList(RequestDVO requestDVO) throws ApplicationException{
	
		String location = CLASS_NAME + ".updateEventPartList()";
		logger.debug("\n Entering "+location);
		int result = 0;
		int count = 0;
		StringBuffer errorRecords = new StringBuffer();
		AbstractDVO absDVO = new AbstractDVO();
		ListDVO listDVO = new ListDVO();
		List<EventPartDVO> eventPartList = new ArrayList<EventPartDVO>();
		Map<String, Object> parameters = new HashMap<String, Object>();
		if(null != requestDVO ) {
    		if(null != requestDVO.getM_userInfoDVO())
    			userInfoDVO = requestDVO.getM_userInfoDVO();
    		if(null != requestDVO.getM_abstractDVO()){
				listDVO = (ListDVO) requestDVO.getM_abstractDVO();
				eventPartList = listDVO.getList();
    		}
		}
		try{
			for(EventPartDVO eventPart : eventPartList){
				if(eventPart.isM_boolRowEdited()){
					parameters = new HashMap<String, Object>();
					parameters.put("eventName", eventPart.getM_strEventName());
					parameters.put("eventRevNo", eventPart.getM_intRevNum());
					parameters.put("partNo", eventPart.getM_strPartNumber());
					parameters.put("partColorCode", eventPart.getM_strPartColor());
					parameters.put("supplierNo", eventPart.getM_strSupplierNo());
					parameters.put("procSectCode", eventPart.getM_strProcGroup());
					parameters.put("partStageCode", eventPart.getM_strCarryExcl()); 
					parameters.put("maintLogonId", userInfoDVO.getM_strUserLogonId());
					parameters.put("dataMaintProgNo", "FCEPMS1");
					result = getJdbcTemplateObject().update(replaceSchemaNames(UPDATE_EVENT_PART_LIST2) , 
							new Object[]{eventPart.getM_strProcGroup() , eventPart.getM_strCarryExcl() , userInfoDVO.getM_strUserLogonId() , "FCEPMS1"
								, eventPart.getM_strEventName() , eventPart.getM_intRevNum() , eventPart.getM_strPartNumber()
								, eventPart.getM_strPartColor() , eventPart.getM_strSupplierNo() , eventPart.getM_strProcGroup() , eventPart.getM_strCarryExcl() } );
					if(result <= 0){
						errorRecords.append((errorRecords.length() == 0) ? count : ", "+count);
					}
					count++;
				}
			}
		} catch( Exception e){
			throwDatabaseException(e);
		}
		absDVO.setObject(errorRecords);
		responseDVO.setM_abstractDVO(absDVO);
	    logger.debug("\n Exiting "+location);
	    return responseDVO;
	}

	public ResponseDVO deleteEventPart(RequestDVO requestDVO) throws ApplicationException{
	
		String location = CLASS_NAME + ".deleteEventPart()";
		logger.debug("\n Entering "+location);
		
		Connection conn = null;
		CallableStatement cstmt = null;
		boolean isSuccess = false;
		HashMapDVO hmapDVO = new HashMapDVO();
		HashMap hmap = new HashMap();
	    try{
			if(null != requestDVO ) {
	    		if(null != requestDVO.getM_userInfoDVO())
	    			userInfoDVO = requestDVO.getM_userInfoDVO();
	    		if(null != requestDVO.getM_abstractDVO())
	    			eventPartDVO = (EventPartDVO)requestDVO.getM_abstractDVO();
			}
	    	
	        conn = getJdbcTemplateObject().getDataSource().getConnection();
	
	        cstmt = conn.prepareCall(replaceSchemaNames(DELETE_EVENT_PART));
	        cstmt.setString(1, eventPartDVO.getM_strEventName());
	        cstmt.setInt(2, eventPartDVO.getM_intRevNum());
	        cstmt.setString(3, eventPartDVO.getM_strPartNumber());
	        cstmt.setString(4, eventPartDVO.getM_strPartColor()); 
	        cstmt.setString(5, eventPartDVO.getM_strSupplierNo());
	        cstmt.setString(6, userInfoDVO.getM_strUserLogonId()); 
	        cstmt.registerOutParameter(7, Types.VARCHAR);
	        cstmt.registerOutParameter(8, Types.VARCHAR);
	        cstmt.execute();
	        returnCode = cstmt.getString(7);
            returnMessage = cstmt.getString(8);
            if(null != returnCode && returnCode.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUCCESS_RETURN_CODE)
            		&& (null == returnMessage || returnMessage.trim().isEmpty())){
            	isSuccess = true;
            } else {
            	isSuccess = false;
            }
       }catch (SQLException e) {
    	   throwDatabaseException(e);
       } finally {
    	   cleanUp(conn , cstmt , null , location);
       }
       hmap.put(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE, returnMessage);
       hmap.put(ApplicationConstantsIF.APP_CONSTANTS.IS_SUCCESS, isSuccess);
       hmapDVO.setM_hmpMap(hmap);
	   responseDVO.setM_abstractDVO(hmapDVO);
	   logger.debug("\n Exiting "+location);
	   return responseDVO;
	}

	public ResponseDVO fetchEventPartDetails(RequestDVO requestDVO) throws ApplicationException{
		
		String location = CLASS_NAME + ".fetchEventPartDetails()";
		logger.debug("\n Entering "+location);
	    responseDVO = new ResponseDVO();
	    HashMapDVO hashMapDVO = new HashMapDVO();
	    HashMap hmap = new HashMap();
	    Boolean isAdd = false;
	    ArrayList<EventPartCostDVO> arlEventPartCostOutList = new ArrayList<EventPartCostDVO>();
	    ArrayList<EventApplicationDVO> arlEventApplicationList = new ArrayList<EventApplicationDVO>();
    	try{
    		if(null != requestDVO ) {
	    		if(null != requestDVO.getM_userInfoDVO())
	    			userInfoDVO = requestDVO.getM_userInfoDVO();
	    		if(null != requestDVO.getM_abstractDVO()){
		    		hashMapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
		    		hmap = hashMapDVO.getM_hmpMap();
		    		isAdd = (Boolean) hmap.get(ApplicationConstantsIF.HMAP_KEY.IS_ADD);
		    		eventPartDVO = new EventPartDVO((EventPartDVO) hmap.get(ApplicationConstantsIF.HMAP_KEY.SELECTED_EVENT_PART_DVO));
		        	eventPartDVO.setM_strEventType(getPhCmsItemCode(eventPartDVO));
	    		}
    		}
        	setEventPartDetails();
        	if(!isAdd){
	            arlEventApplicationList = getPartApplicationList();//called from here for event application list on maintain event part screen
	            if(ApplicationConstantsIF.APP_CONSTANTS.NEW_MODEL_EVENT_TYPE.equalsIgnoreCase(eventPartDVO.getM_strEventType()))
	            	arlEventPartCostOutList = getNMPartCostList();
	            else if(ApplicationConstantsIF.APP_CONSTANTS.BUDGET_EVENT_TYPE.equalsIgnoreCase(eventPartDVO.getM_strEventType()))
	            	arlEventPartCostOutList = getBUPartCostList();
	            else if(ApplicationConstantsIF.APP_CONSTANTS.MASS_PRODUCTION_EVENT_TYPE.equalsIgnoreCase(eventPartDVO.getM_strEventType()))
	            	arlEventPartCostOutList = getMPPartCostList();
        	}
            eventPartDVO.setM_arlEventApps(arlEventApplicationList);
            eventPartDVO.setM_arlEventPartCosts(arlEventPartCostOutList);
        } catch (Exception e) {
        	throwDatabaseException(e);
        }
        responseDVO.setM_abstractDVO(eventPartDVO);
	    logger.debug("Exiting : " + location);
        return responseDVO;
	}

	private void setEventPartDetails() {
		String location = CLASS_NAME + ".getEventPartDetails()";
		logger.debug("Entered : " + location);
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		if(null != eventPartDVO){
			resultList = getJdbcTemplateObject().queryForList(GET_PART_DETAILS 
					, new Object[]{eventPartDVO.getM_strEventName() , eventPartDVO.getM_intRevNum()
					, eventPartDVO.getM_strPartNumber() , eventPartDVO.getM_strPartColor() , eventPartDVO.getM_strSupplierNo()});  
			for(Map<String , Object> result : resultList){
				
				eventPartDVO.setM_strEventName(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_NAME_COLUMN)))));
				eventPartDVO.setM_intRevNum(((BigDecimal)result.get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_REV_NO_COLUMN)).intValue());
				eventPartDVO.setM_strPartNumber(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_NO_COLUMN)))));
				eventPartDVO.setM_strPartColor(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_COLOR_CODE_COLUMN)))));
				eventPartDVO.setM_strSupplierNo(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.SUPPLIER_NO_COLUMN)))));
				eventPartDVO.setM_strProcGroup(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PROC_SECT_CODE_COLUMN)))));
				eventPartDVO.setM_strCarryExcl(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_STAGE_CODE_COLUMN)))));
				eventPartDVO.setM_strRptCurr(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.RPT_CURRENCY_CODE_COLUMN)))));
				eventPartDVO.setM_strPmtCurr(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.ISO_CURRENCY_CODE_COLUMN)))));
				eventPartDVO.setM_strDCLevel(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.DC_NO_COLUMN)))));
				eventPartDVO.setM_strAmortVolume(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.EST_CYCLE_UNIT_QTY_COLUMN)))));
				eventPartDVO.setM_intInvestCostCode((Integer)result.get(ApplicationConstantsIF.APP_CONSTANTS.INVEST_COST_CODE_COLUMN));
				eventPartDVO.setM_intPartAddCode((Integer)result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_ADD_CODE_COLUMN));
				break;
			}
		}
		
		logger.debug("Exiting : " + location);
	}

	private String getPhCmsItemCode(EventPartDVO eventPartDVO2) {
		String location = CLASS_NAME + ".getPhCmsItemCode()";
		logger.debug("Entered : " + location);
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		String type = null;
		if(null != eventPartDVO){
			if(null != eventPartDVO.getM_strEventName() && !eventPartDVO.getM_strEventName().trim().isEmpty()){
				resultList = getJdbcTemplateObject().queryForList(GET_PH_CMS_ITEM_CODE , new Object[]{eventPartDVO.getM_strEventName() , eventPartDVO.getM_intRevNum()});  
				for(Map<String , Object> result : resultList){
					type = Utility.convertNullToBlank(
							Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PH_CMS_ITEM_CODE_COLUMN))));
					break;
				}
			}
		}
		logger.debug("Exiting : " + location);
		return type;
	}

	private ArrayList<EventPartCostDVO> getNMPartCostList() throws ApplicationException {
		String location = CLASS_NAME + ".getNMPartCostList()";
		logger.debug("Entered : " + location);
		
		Connection connection = null;
	    CallableStatement callableSt = null;
	    ResultSet rs = null;
	    
	    ArrayList<EventPartCostDVO> arlPartCostList = new ArrayList<EventPartCostDVO>();
		try{
			connection = getJdbcTemplateObject().getDataSource().getConnection();
			callableSt = connection.prepareCall(replaceSchemaNames(GET_NM_PART_COST_LIST));
            callableSt.setString(1, eventPartDVO.getM_strEventName());
            callableSt.setInt(2, eventPartDVO.getM_intRevNum());
            callableSt.setString(3, eventPartDVO.getM_strPartNumber());
            callableSt.setString(4, eventPartDVO.getM_strPartColor());
            callableSt.setString(5, "");
            callableSt.setString(6, eventPartDVO.getM_strSupplierNo());
            callableSt.setString(7, eventPartDVO.getM_strRptCurr()); 
            callableSt.setString(8, "");
            callableSt.setString(9, "");
            callableSt.setString(10, "");
            callableSt.setString(11, "");
            callableSt.setString(12, "");
            callableSt.setString(13, "");
            callableSt.setInt(14, 0);
            callableSt.setString(15, "S"); 
            callableSt.registerOutParameter(16, Types.VARCHAR);
            callableSt.registerOutParameter(17, Types.VARCHAR);
            boolean results = false;
            results = callableSt.execute();
            EventPartCostDVO partCostDVO =  null;
			int rscount = -1;
			int intRowKey = 0;
		    do {
		       if (results) {
		    	  rs = callableSt.getResultSet();
		          while(rs.next()) {
		        	  partCostDVO = new EventPartCostDVO();
		        	  partCostDVO.setM_strItemEventCode(eventPartDVO.getM_strEventType());
		        	  partCostDVO.setM_bigEventRev(new BigDecimal(eventPartDVO.getM_intRevNum()));
		        	  partCostDVO.setM_strPartNo(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(1))));
		        	  partCostDVO.setM_strPartColor(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(2))));
		        	  partCostDVO.setM_strPartName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(3))));
		        	  partCostDVO.setM_strPlantLoc(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(4))));
		        	  partCostDVO.setM_nSupplierNumber(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(5))));
		        	  partCostDVO.setM_strSupplierName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(6))));
		        	  partCostDVO.setM_strProcGroup(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(7))));
		        	  partCostDVO.setM_strCarryExclusive(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(8))));
		        	  partCostDVO.setM_strRptCurr(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(9))));
		        	  partCostDVO.setM_strBaseCost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(24)));
		        	  partCostDVO.setM_dTotalE2GCost(rs.getDouble(25));
		        	  partCostDVO.setM_dTotalPhCost(rs.getDouble(26));
		        	  partCostDVO.setM_dTotalSupCost(rs.getDouble(27));
		        	  partCostDVO.setM_dGap(rs.getDouble(28));
		        	  partCostDVO.setM_strTBACost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(29)));
		        	  partCostDVO.setM_nEventPartCostRowKey(++intRowKey);
		        	  arlPartCostList.add(partCostDVO);
	              }
		          rs.close();
		          break;
		       } else {
		    	   rscount = callableSt.getUpdateCount();
		       }
		       results = callableSt.getMoreResults();
		    } while (results || rscount != -1);
		} catch (SQLException e) {
     	    throwDatabaseException(e);
        } finally {
        	cleanUp(connection , callableSt , rs , location);
        }
        logger.debug("Exiting : " + location);
		return arlPartCostList;
	}
	
	private ArrayList<EventPartCostDVO> getBUPartCostList() throws ApplicationException {
		String location = CLASS_NAME + ".getBUPartCostList()";
		logger.debug("Entered : " + location);
		
		Connection connection = null;
	    CallableStatement callableSt = null;
	    ResultSet rs = null;
	    
	    ArrayList<EventPartCostDVO> arlPartCostList = new ArrayList<EventPartCostDVO>();
		try{
			connection = getJdbcTemplateObject().getDataSource().getConnection();
			callableSt = connection.prepareCall(replaceSchemaNames(GET_BU_PART_COST_LIST));
            callableSt.setString(1, eventPartDVO.getM_strEventName());
            callableSt.setInt(2, eventPartDVO.getM_intRevNum());
            callableSt.setString(3, eventPartDVO.getM_strPartNumber());
            callableSt.setString(4, eventPartDVO.getM_strPartColor());
            callableSt.setString(5, eventPartDVO.getM_strSupplierNo());
            callableSt.setString(6, "");
            callableSt.setString(7, "");
            callableSt.setString(8, "");
            callableSt.setString(9, "");
            callableSt.setString(10, "");
            callableSt.setString(11, "");
            callableSt.setInt(12, 12);
            callableSt.setString(13, "FCEPMD1");
            callableSt.setString(14, userInfoDVO.getM_strUserLogonId()); 
            callableSt.registerOutParameter(15, Types.VARCHAR);
            callableSt.registerOutParameter(16, Types.VARCHAR);
            boolean results = false;
            results = callableSt.execute();
            EventPartCostDVO partCostDVO =  null;
			int rscount = -1;
			int intRowKey = 0;
		    do {
		       if (results) {
		    	  rs = callableSt.getResultSet();
		          while(rs.next()) {
		        	  partCostDVO = new EventPartCostDVO();
		        	  partCostDVO.setM_strItemEventCode(eventPartDVO.getM_strEventType());
		        	  partCostDVO.setM_bigEventRev(new BigDecimal(eventPartDVO.getM_intRevNum()));
		        	  partCostDVO.setM_strEventName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(1))));
		        	  partCostDVO.setM_strEventRev(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(2))));
		        	  partCostDVO.setM_strPartNo(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(3))));
		        	  partCostDVO.setM_strPartColor(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(4))));
		        	  partCostDVO.setM_strPartName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(10))));
		        	  partCostDVO.setM_partName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(10))));
		        	  partCostDVO.setM_strPlantLoc(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(6))));
		        	  partCostDVO.setM_nSupplierNumber(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(5))));
		        	  partCostDVO.setM_strSupplierName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(11))));
		        	  partCostDVO.setM_strProcGroup(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(8))));
		        	  partCostDVO.setM_strCarryExclusive(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(7))));
		        	  partCostDVO.setM_strPartStage(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(7))));
		        	  partCostDVO.setM_strRptCurr(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(9))));
		        	  partCostDVO.setM_strBaseCost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(12)));
		        	  partCostDVO.setM_nEventPartCostRowKey(++intRowKey);
		        	  arlPartCostList.add(partCostDVO);
	              }
		          rs.close();
		          break;
		       } else {
		    	   rscount = callableSt.getUpdateCount();
		       }
		       results = callableSt.getMoreResults();
		    } while (results || rscount != -1);
		} catch (SQLException e) {
     	   throwDatabaseException(e);
        } finally {
        	cleanUp(connection , callableSt , rs , location);
        }
        logger.debug("Exiting : " + location);
		return arlPartCostList;
	}
	
	private ArrayList<EventPartCostDVO> getMPPartCostList() throws ApplicationException {
		String location = CLASS_NAME + ".getMPPartCostList()";
		logger.debug("Entered : " + location);
		
		Connection connection = null;
	    CallableStatement callableSt = null;
	    ResultSet rs = null;
	    int intRowKey = 0;
	    
	    ArrayList<EventPartCostDVO> arlPartCostList = new ArrayList<EventPartCostDVO>();
		try{
			connection = getJdbcTemplateObject().getDataSource().getConnection();
			callableSt = connection.prepareCall(replaceSchemaNames(GET_MP_PART_COST_LIST));
            callableSt.setString(1, eventPartDVO.getM_strEventName());
            callableSt.setInt(2, eventPartDVO.getM_intRevNum());
            callableSt.setString(3, eventPartDVO.getM_strPartNumber());
            callableSt.setString(4, eventPartDVO.getM_strPartColor());
            callableSt.setString(5, "");
            callableSt.setString(6, eventPartDVO.getM_strSupplierNo());
            callableSt.setString(7, eventPartDVO.getM_strRptCurr()); 
            callableSt.setString(8, eventPartDVO.getM_strPmtCurr());
            callableSt.setString(9, eventPartDVO.getM_strProcGroup());
            callableSt.setString(10, "");
            callableSt.setString(11, "");
            callableSt.setString(12, "");
            callableSt.setDouble(13, 0);
            callableSt.setString(14, "");
            callableSt.setString(15, "");
            callableSt.setString(16, userInfoDVO.getM_strUserLogonId()); 
            callableSt.registerOutParameter(17, Types.VARCHAR);
            callableSt.registerOutParameter(18, Types.VARCHAR);
            boolean results = false;
            results = callableSt.execute();
            EventPartCostDVO partCostDVO =  null;
			int rscount = -1;
		    do {
		       if (results) {
		    	  rs = callableSt.getResultSet();
		          while(rs.next()) {
		        	  partCostDVO = new EventPartCostDVO();
		        	  partCostDVO.setM_strItemEventCode(eventPartDVO.getM_strEventType());
		        	  partCostDVO.setM_bigEventRev(new BigDecimal(eventPartDVO.getM_intRevNum()));
		        	  partCostDVO.setM_strEventName(eventPartDVO.getM_strEventName());
		        	  partCostDVO.setM_bigEventRev(BigDecimal.valueOf(eventPartDVO.getM_intRevNum()));
		        	  partCostDVO.setM_strPartNo(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(1))));
		        	  partCostDVO.setM_strPartColor(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(2))));
		        	  partCostDVO.setM_strPartName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(3))));
		        	  partCostDVO.setM_partName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(3))));
		        	  partCostDVO.setM_strPlantLoc(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(4))));
		        	  partCostDVO.setM_nSupplierNumber(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(5))));
		        	  partCostDVO.setM_strSupplierName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(6))));
		        	  partCostDVO.setM_strProcGroup(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(7))));
		        	  partCostDVO.setM_strCarryExclusive(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(8))));
		        	  partCostDVO.setM_strRptCurr(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(9))));
		        	  partCostDVO.setM_strBaseCost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(10)));
		        	  partCostDVO.setM_strCurrMnthCstChng(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(11)));
		        	  partCostDVO.setM_strNewCost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(12)));
		        	  partCostDVO.setM_strPartQuoteProcess(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(13)));
		        	  partCostDVO.setM_strTBACost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(14)));
		        	  partCostDVO.setM_nEventPartCostRowKey(++intRowKey);
		        	  partCostDVO.setM_strProcBaseCostComments(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(33))));
		        	  arlPartCostList.add(partCostDVO);
	              }
		          rs.close();
		          break;
		       } else {
		    	   rscount = callableSt.getUpdateCount();
		       }
		       results = callableSt.getMoreResults();
		    } while (results || rscount != -1);
		} catch (SQLException e) {
     	   	throwDatabaseException(e);
        } finally {
        	cleanUp(connection , callableSt , rs , location);
        }
        logger.debug("Exiting : " + location);
		return arlPartCostList;
	}

	private ArrayList<EventApplicationDVO> getPartApplicationList() throws ApplicationException {
		String location = CLASS_NAME + ".getPartApplicationList()";
		logger.debug("Entered : " + location);
		
		Connection connection = null;
	    CallableStatement callableSt = null;
	    ResultSet rs = null;
	    DecimalFormat df = new DecimalFormat("#.####");
	    ArrayList<EventApplicationDVO> arlEventAppList = new ArrayList<EventApplicationDVO>();
		try{
			connection = getJdbcTemplateObject().getDataSource().getConnection();
			callableSt = connection.prepareCall(replaceSchemaNames(GET_PART_APPLICATION_LIST));//need to get grade, AT/MT, Is supply from this SP for event part maintain screen
            callableSt.setString(1, eventPartDVO.getM_strEventName());
            callableSt.setInt(2, eventPartDVO.getM_intRevNum());
            callableSt.setString(3, eventPartDVO.getM_strPartNumber());
            callableSt.setString(4, eventPartDVO.getM_strPartColor());
            callableSt.setString(5, eventPartDVO.getM_strSupplierNo());
            callableSt.setString(6, ""); 
            callableSt.setString(7, eventPartDVO.getM_strProcGroup());
            callableSt.setString(8, ""); 
            callableSt.setString(9, ""); 
            callableSt.setString(10, ""); 
            callableSt.setString(11, ""); 
            callableSt.setString(12, ""); 
            callableSt.setString(13, ""); 
            callableSt.setString(14, ">="); 
            callableSt.setInt(15, 0); //
            callableSt.setString(16, "DETAIL");
            callableSt.setString(17, "FCEPMS1");
            callableSt.setString(18, userInfoDVO.getM_strUserLogonId()); 
            callableSt.registerOutParameter(19, Types.VARCHAR);
            callableSt.registerOutParameter(20, Types.VARCHAR);
            boolean results = false;
            results = callableSt.execute();
            returnCode=callableSt.getString(19);
            returnMessage = callableSt.getString(20);
            EventApplicationDVO eventApplicationDVO =  null;
			int rscount = -1;
		    do {
		       if (results) {
		    	  rs = callableSt.getResultSet();
		          while(rs.next()) {
		        	  eventApplicationDVO = new EventApplicationDVO();
		        	  eventApplicationDVO.setM_strEventName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(1))));
		        	  eventApplicationDVO.setM_intRevNo(rs.getInt(2));
		        	  eventApplicationDVO.setM_strPartNumber(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(3))));
		        	  eventApplicationDVO.setM_strPartColor(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(5))));
		        	  eventApplicationDVO.setM_strPartName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(4))));
		        	  eventApplicationDVO.setM_strSupplierNumber(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(6))));
		        	  eventApplicationDVO.setM_strSupplierName(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(7))));
		        	  eventApplicationDVO.setM_strShipTo(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(17))));
		        	  eventApplicationDVO.setM_strSection(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(11))));
		        	  eventApplicationDVO.setM_strDesignSection(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(11))));
		        	  eventApplicationDVO.setM_strHPlant(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(8))));
		        	  eventApplicationDVO.setM_strTPlant(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(9))));
		        	  eventApplicationDVO.setM_strModel(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(10))));
		        	  eventApplicationDVO.setM_strType(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(12))));
		        	  eventApplicationDVO.setM_strMTCType(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(12))));
		        	  eventApplicationDVO.setM_strOption(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(13))));
		        	  eventApplicationDVO.setM_strMTCOption(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(13))));
		        	  eventApplicationDVO.setM_strCategory(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(14))));
		        	  eventApplicationDVO.setM_strQty(rs.getString(16));
		        	  eventApplicationDVO.setM_intQuantity(rs.getBigDecimal(16).intValue());
		        	  eventApplicationDVO.setM_strShareRate(df.format(rs.getDouble(15)));
		        	  eventApplicationDVO.setM_intRate(rs.getBigDecimal(15).intValue());
		        	  
		        	  eventApplicationDVO.setM_strVehicle(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(18))));
		        	  eventApplicationDVO.setM_strGrade(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(20))));
		        	  eventApplicationDVO.setM_strMTAT(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(19))));
		        	  eventApplicationDVO.setM_strSupply(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(21)).toUpperCase()));
		        	  eventApplicationDVO.setM_strIsCopyBOM(Utility.convertNullToBlank(Utility.trimStringValue(rs.getString(22))));
		        	  
		        	  arlEventAppList.add(eventApplicationDVO);
	              }
		          rs.close();
		          break;
		       } else {
		    	   rscount = callableSt.getUpdateCount();
		       }
		       results = callableSt.getMoreResults();
		    } while (results || rscount != -1);
		} catch (SQLException e) {
     	   	throwDatabaseException(e);
        } finally {
        	cleanUp(connection , callableSt , rs , location);
        }
        logger.debug("Exiting : " + location);
		return arlEventAppList;
	}

	public ResponseDVO updateEventApplication(RequestDVO requestDVO) throws ApplicationException {
		String location = CLASS_NAME + ".updateEventApplication()";
		logger.debug("\n Entering "+location);
		int result = 0;
		int count = 0;
		StringBuffer errorRecords = new StringBuffer();
		StringBuffer errorRecordsForAttachedEvent = new StringBuffer();
		AbstractDVO absDVO = new AbstractDVO();
		ListDVO listDVO = new ListDVO();
		List<EventApplicationDVO> eventAppList = new ArrayList<EventApplicationDVO>();
		List<EventApplicationDVO> eventAppListBudget = new ArrayList<EventApplicationDVO>();
		String str_DataMaintProg = "FCS699P"; // PI-DATA-MAINT-PROG-NO
		HashMapDVO hMapDVO = new HashMapDVO(); 
		UserInfoDVO userInfoDVO=requestDVO.getM_userInfoDVO();
		hMapDVO=(HashMapDVO) requestDVO.getM_abstractDVO().getObject();
		eventAppList=(ArrayList<EventApplicationDVO>) hMapDVO.getM_hmpMap().get("MAIN_EVENT_LIST");
		eventAppListBudget=(ArrayList<EventApplicationDVO>) hMapDVO.getM_hmpMap().get("ATTACHED_EVENT_LIST");
		final String procedureCall = replaceSchemaNames("{call --PROC_SCHEMA--.FCS699P(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}");
		try {
			for(EventApplicationDVO eventApp : eventAppList){//if required need to update grade, AT/MT, is Supply in FCEPA1 table
				if(!eventApp.getM_strEventName().contains("KI")){
					result = getJdbcTemplateObject().update(replaceSchemaNames(UPDATE_EVENT_APPLICATION_DETAILS) 
							, new Object[]{eventApp.getM_strShareRate() , eventApp.getM_strQty() , eventApp.getM_strEventName() , eventApp.getM_intRevNo() 
						, eventApp.getM_strPartNumber() , eventApp.getM_strPartColor() , eventApp.getM_strSupplierNumber() , eventApp.getM_strShipTo()
						, eventApp.getM_strSection() , eventApp.getM_strTPlant() , eventApp.getM_strModel(), eventApp.getM_strType() 
						, eventApp.getM_strOption() , eventApp.getM_strCategory()
						/*, eventApp.getM_strGrade() ,eventApp.getM_strMTAT(),eventApp.getM_strSupply()*/
					});
					if(result <= 0){
						errorRecords.append((errorRecords.length() == 0) ? count : ", "+count);
					}
					count++;
				}else{
					Connection connection = null;
					try{
						//Get Connection instance from dataSource
						connection = getJdbcTemplateObject().getDataSource().getConnection();
						CallableStatement callableSt = connection.prepareCall(procedureCall);

						callableSt.setString(1, eventApp.getM_strEventName().trim());
						callableSt.setString(2, String.valueOf(eventApp.getM_intRevNo()).trim());
						callableSt.setString(3,  eventApp.getM_strTPlant().trim());
						callableSt.setString(4, eventApp.getM_strPartNumber());
						callableSt.setString(5, eventApp.getM_strPartColor());
						callableSt.setString(6, eventApp.getM_strSupplierNumber());
						callableSt.setString(7, eventApp.getM_strShipTo());
						callableSt.setString(8, eventApp.getM_strSection());
						callableSt.setString(9, eventApp.getM_strModel());
						callableSt.setString(10, eventApp.getM_strType());
						callableSt.setString(11, eventApp.getM_strOption());
						callableSt.setString(12, eventApp.getM_strCategory());
						callableSt.setString(13, eventApp.getM_strHPlant());
						callableSt.setBigDecimal(14, new BigDecimal(eventApp.getM_strShareRate()));
						callableSt.setInt(15, Integer.parseInt(eventApp.getM_strQty()));
						callableSt.setString(16, str_DataMaintProg);
						callableSt.setString(17, userInfoDVO.getM_strUserLogonId());
						callableSt.registerOutParameter(18, Types.VARCHAR);
						callableSt.registerOutParameter(19, Types.VARCHAR);

						int status = callableSt.executeUpdate();
						returnCode = callableSt.getString(17);
				        returnMessage = callableSt.getString(18);
						logger.debug("\n FCS699P SQL Code : "+callableSt.getString(18));
						logger.debug("\n FCS699P SQL Message : "+callableSt.getString(19));
						if(null != returnCode && returnCode.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUCCESS_RETURN_CODE)
			            		&& (null == returnMessage || returnMessage.trim().isEmpty())){
							//Update is Successful
			            } else {
			            	errorRecords.append((errorRecords.length() == 0) ? count : ", "+count);
			            }
						count++;
					} catch(Exception e){
						throwDatabaseException(e);
					}finally {
						if(connection != null)
							try {
								connection.close();
							} catch (SQLException e) {
								e.printStackTrace();
							}
					}
				}
			}
			count=0;
			for(EventApplicationDVO eventApp : eventAppListBudget){/*
				result = getJdbcTemplateObject().update(replaceSchemaNames(UPDATE_EVENT_APPLICATION_DETAILS) 

						, new Object[]{eventApp.getM_strShareRate() , eventApp.getM_strQty() , eventApp.getM_strEventName() , eventApp.getM_intRevNo() 
					, eventApp.getM_strPartNumber() , eventApp.getM_strPartColor() , eventApp.getM_strSupplierNumber() , eventApp.getM_strShipTo()
					, eventApp.getM_strSection() , eventApp.getM_strTPlant() , eventApp.getM_strModel(), eventApp.getM_strType() 
					, eventApp.getM_strOption() , eventApp.getM_strCategory()
					, eventApp.getM_strGrade() ,eventApp.getM_strMTAT(),eventApp.getM_strSupply()
				});
				
			 */

				Connection connection = null;
				try{
					//Get Connection instance from dataSource
					connection = getJdbcTemplateObject().getDataSource().getConnection();
					CallableStatement callableSt = connection.prepareCall(procedureCall);

					callableSt.setString(1, eventApp.getM_strEventName().trim());
					callableSt.setString(2, String.valueOf(eventApp.getM_intRevNo()).trim());
					callableSt.setString(3,  eventApp.getM_strTPlant().trim());
					callableSt.setString(4, eventApp.getM_strPartNumber());
					callableSt.setString(5, eventApp.getM_strPartColor());
					callableSt.setString(6, eventApp.getM_strSupplierNumber());
					callableSt.setString(7, eventApp.getM_strShipTo());
					callableSt.setString(8, eventApp.getM_strSection());
					callableSt.setString(9, eventApp.getM_strModel());
					callableSt.setString(10, eventApp.getM_strType());
					callableSt.setString(11, eventApp.getM_strOption());
					callableSt.setString(12, eventApp.getM_strCategory());
					callableSt.setString(13, eventApp.getM_strHPlant());
					callableSt.setBigDecimal(14, new BigDecimal(eventApp.getM_strShareRate()));
					callableSt.setInt(15, Integer.parseInt(eventApp.getM_strQty()));
					callableSt.setString(16, str_DataMaintProg);
					callableSt.setString(17, userInfoDVO.getM_strUserLogonId());
					callableSt.registerOutParameter(18, Types.VARCHAR);
					callableSt.registerOutParameter(19, Types.VARCHAR);

					int status = callableSt.executeUpdate();
					returnCode = callableSt.getString(18);
			        returnMessage = callableSt.getString(19);
					logger.debug("\n FCS699P SQL Code : "+callableSt.getString(18));
					logger.debug("\n FCS699P SQL Message : "+callableSt.getString(19));
					if(null != returnCode && returnCode.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUCCESS_RETURN_CODE)
		            		&& (null == returnMessage || returnMessage.trim().isEmpty())){
						//Update is Successful
		            } else {
		            	    	// Records of Attached Event for which data is not updated will not be shown on Screen.
		            }
					count++;
				} catch(Exception e){
					throwDatabaseException(e);
				}finally {
					if(connection != null)
						try {
							connection.close();
						} catch (SQLException e) {
							e.printStackTrace();
						}
				}
			}
		} catch( Exception e){
			throwDatabaseException(e);
		}
		errorRecords.append(errorRecordsForAttachedEvent);
		absDVO.setObject(errorRecords);
		responseDVO.setM_abstractDVO(absDVO);
		logger.debug("\n Exiting "+location);
		return responseDVO;
	}
		
	public String validateEventIsActualOrBudget(RequestDVO requestDVO){
		
		logger.debug("\n Entering validateEventIsActualOrBudget ");
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		String type = null;
		
		if(null != requestDVO){
			EventPartDVO eaDVO = (EventPartDVO)requestDVO.getM_abstractDVO();
			if(null != eaDVO.getM_strEventName() && !eaDVO.getM_strEventName().trim().isEmpty()){
				resultList = getJdbcTemplateObject().queryForList(GET_PH_CMS_ITEM_CODE , new Object[]{eaDVO.getM_strEventName() , eaDVO.getM_intRevNum()});  
				for(Map<String , Object> result : resultList){
					type = Utility.convertNullToBlank(
							Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PH_CMS_ITEM_CODE_COLUMN))));
					break;
				}
			}
		}
		logger.debug("\n Exiting validateEventIsActualOrBudget ");
		return type;
	}

public String[] validateActEventIsAttachedToBudget(RequestDVO requestDVO){
		
		logger.debug("\n Entering validateActEventIsAttachedToBudget ");
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		String[] typeRev = new String[2];
		
		if(null != requestDVO){
			EventPartDVO epDVO = (EventPartDVO)requestDVO.getM_abstractDVO();
			if(null != epDVO.getM_strEventName() && !epDVO.getM_strEventName().trim().isEmpty()){
				resultList = getJdbcTemplateObject().queryForList(CHECK_ACTEVENT_INANYPRIOR_EVENT , new Object[]{epDVO.getM_strEventName() , epDVO.getM_intRevNum()});
				for(Map<String , Object> result : resultList){
					typeRev[0] = Utility.convertNullToBlank(Utility.trimStringValue(String.valueOf(result.get("PH_COST_EVENT_NAME"))));
					typeRev[1] = Utility.convertNullToBlank(Utility.trimStringValue(String.valueOf(result.get("EVENT_REV_NO"))));
					
					break;
				}
			}
		}
		logger.debug("\n Exiting validateActEventIsAttachedToBudget ");
		return typeRev;
	}
	
	public String validatePriorBudgetEventFreezCheck(RequestDVO requestDVO,String[] priorBudgetEventAndRev){
	
		logger.debug("\n Entering validatePriorBudgetEventFreezCheck ");
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		String type = null;
		
		if(null != requestDVO){
			EventPartDVO epDVO = (EventPartDVO)requestDVO.getM_abstractDVO();
			if(null != epDVO.getM_strEventName() && !epDVO.getM_strEventName().trim().isEmpty() 
					&& priorBudgetEventAndRev!=null && !"".equalsIgnoreCase(priorBudgetEventAndRev[0])){
				resultList = getJdbcTemplateObject().queryForList(FREEZE_CHECK_QUERY , new Object[]{priorBudgetEventAndRev[0] , priorBudgetEventAndRev[1]});  
				for(Map<String , Object> result : resultList){
					type = Utility.convertNullToBlank(
							Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.UPD_ACTIVITY_CODE_COLUMN))));
					break;
				}
			}
		}
		logger.debug("\n Exiting validatePriorBudgetEventFreezCheck ");
		return type;
	}
	
	public ResponseDVO addEventPart(RequestDVO requestDVO) throws ApplicationException {
		String location = CLASS_NAME + ".addEventPart()";
		logger.debug("Entered : " + location);
		
		boolean isSuccess = false;
		Connection connection = null;
	    
	    HashMap hmap = new HashMap();
	    HashMapDVO hmapDVO = new HashMapDVO();
	    if(null != requestDVO ) {
    		if(null != requestDVO.getM_userInfoDVO())
    			userInfoDVO = requestDVO.getM_userInfoDVO();
    		if(null != requestDVO.getM_abstractDVO())
    			hmapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
   		}
		
		try{
			hmap = hmapDVO.getM_hmpMap();
			eventPartDVO = (EventPartDVO) hmap.get(ApplicationConstantsIF.HMAP_KEY.SELECTED_EVENT_PART_DVO);
			connection = getJdbcTemplateObject().getDataSource().getConnection();
			insertEventPart(connection);
            if(null != returnCode && returnCode.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUCCESS_RETURN_CODE)
            		&& (null == returnMessage || returnMessage.trim().isEmpty())){
            	isSuccess = true;
            } else {
            	isSuccess = false;
            }
		} catch (Exception e) {
     	   	throwDatabaseException(e);
        } finally {
        	cleanUp(connection, null, null, location);
        }
        hmap = new HashMap();
        hmap.put(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE, returnMessage);
        hmap.put(ApplicationConstantsIF.APP_CONSTANTS.IS_SUCCESS, isSuccess);
        hmapDVO.setM_hmpMap(hmap);
 	   	responseDVO.setM_abstractDVO(hmapDVO);
 	   	logger.debug("Exiting : " + location);
 	   	return responseDVO;
	}

	/**
	 * @param connection
	 * @return
	 * @throws SQLException
	 * @throws ApplicationException 
	 */
	private void insertEventPart(Connection connection)
			throws SQLException, ApplicationException {
		String location = CLASS_NAME + ".insertEventPart()";
		logger.debug("Entered : " + location);
		CallableStatement callableSt = null;
		try{
			callableSt = connection.prepareCall(replaceSchemaNames(ADD_NEW_EVENT_PART));
			callableSt.setString(1, eventPartDVO.getM_strEventName());
			callableSt.setInt(2, eventPartDVO.getM_intRevNum());
			callableSt.setString(3, eventPartDVO.getM_strPartNumber());
			callableSt.setString(4, eventPartDVO.getM_strPartColor());
			callableSt.setString(5, eventPartDVO.getM_strSupplierNo());
			callableSt.setString(6, Utility.convertNullToBlank(eventPartDVO.getM_strCarryExcl())); 
			callableSt.setString(7, eventPartDVO.getM_strProcGroup());
			callableSt.setString(8, eventPartDVO.getM_strRptCurr()); 
			callableSt.setString(9, eventPartDVO.getM_strPmtCurr()); 
			callableSt.setString(10, eventPartDVO.getM_strDCLevel());
			callableSt.setString(11, ""); 
			callableSt.setDouble(12, Double.parseDouble(null != eventPartDVO.getM_strAmortVolume() && !eventPartDVO.getM_strAmortVolume().isEmpty()
            		? eventPartDVO.getM_strAmortVolume() : "0")); 
			callableSt.setInt(13, eventPartDVO.getM_intInvestCostCode()); 
			callableSt.setInt(14, eventPartDVO.getM_intPartAddCode()); 
			callableSt.setString(15, "FCEPMS1");
			callableSt.setString(16, userInfoDVO.getM_strUserLogonId());
			callableSt.registerOutParameter(17, Types.VARCHAR);
			callableSt.registerOutParameter(18, Types.VARCHAR);
			callableSt.execute();
			returnCode = callableSt.getString(17);
			returnMessage = callableSt.getString(18);
		} catch(SQLException sqlEx){
			throw sqlEx;
		} finally {
			cleanUp(null , callableSt , null , location);
		}
		logger.debug("Exiting : " + location);
	}
	
	public ResponseDVO updateEventPart(RequestDVO requestDVO) throws ApplicationException {
		String location = CLASS_NAME + ".updateEventPart()";
		logger.debug("Entered : " + location);
		
		boolean isSuccess = false;
		Connection connection = null;
	    CallableStatement callableSt = null;
	    
	    HashMapDVO hmapDVO = new HashMapDVO();
	    HashMap hmap = new HashMap();
	    EventPartDVO oldEventPartDVO = new EventPartDVO();
		try{
			if(null != requestDVO ) {
	    		if(null != requestDVO.getM_userInfoDVO())
	    			userInfoDVO = requestDVO.getM_userInfoDVO();
	    		if(null != requestDVO.getM_abstractDVO()){
	    			hmapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
	    			hmap = hmapDVO.getM_hmpMap();
	    			eventPartDVO = (EventPartDVO) hmap.get(ApplicationConstantsIF.HMAP_KEY.NEW_EVENT_PART_DVO);
	    			oldEventPartDVO = (EventPartDVO) hmap.get(ApplicationConstantsIF.HMAP_KEY.OLD_EVENT_PART_DVO);
	    		}
			}
			connection = getJdbcTemplateObject().getDataSource().getConnection();
			callableSt = connection.prepareCall(replaceSchemaNames(UPDATE_EVENT_PART_DETAILS));
			callableSt.setString(1, oldEventPartDVO.getM_strEventName());
            callableSt.setInt(2, oldEventPartDVO.getM_intRevNum());
            callableSt.setString(3, oldEventPartDVO.getM_strPartNumber());
            callableSt.setString(4, oldEventPartDVO.getM_strPartColor());
            callableSt.setString(5, oldEventPartDVO.getM_strSupplierNo());
            callableSt.setString(6, eventPartDVO.getM_strEventName());
            callableSt.setInt(7, eventPartDVO.getM_intRevNum());
            callableSt.setString(8, eventPartDVO.getM_strPartNumber());
            callableSt.setString(9, eventPartDVO.getM_strPartColor());
            callableSt.setString(10, eventPartDVO.getM_strSupplierNo());
            callableSt.setString(11, eventPartDVO.getM_strCarryExcl()); 
            callableSt.setString(12, eventPartDVO.getM_strProcGroup());
            callableSt.setString(13, eventPartDVO.getM_strRptCurr()); 
            callableSt.setString(14, eventPartDVO.getM_strPmtCurr()); 
            callableSt.setString(15, eventPartDVO.getM_strDCLevel());
            callableSt.setInt(16, Integer.parseInt(null != eventPartDVO.getM_strAmortVolume() && !eventPartDVO.getM_strAmortVolume().isEmpty()
            		? eventPartDVO.getM_strAmortVolume() : "0")); 
            callableSt.setInt(17, eventPartDVO.getM_intInvestCostCode()); 
            callableSt.setInt(18, eventPartDVO.getM_intPartAddCode()); 
            callableSt.setString(19, "FCEPMS1");
            callableSt.setString(20, userInfoDVO.getM_strUserLogonId());
            callableSt.setString(21, eventPartDVO.getM_strPartName());
            callableSt.registerOutParameter(22, Types.VARCHAR);
            callableSt.registerOutParameter(23, Types.VARCHAR);
            callableSt.execute();
            returnCode = callableSt.getString(22);
            returnMessage = callableSt.getString(23);
            if(null != returnCode && returnCode.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUCCESS_RETURN_CODE)
            		&& (null == returnMessage || returnMessage.trim().isEmpty())){
            	isSuccess = true;
            } else {
            	isSuccess = false;
            }
		} catch (SQLException e) {
     	   throwDatabaseException(e);
        } finally {
        	cleanUp(connection , callableSt , null , location);
        }
        hmap = new HashMap();
        hmap.put(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE, returnMessage);
        hmap.put(ApplicationConstantsIF.APP_CONSTANTS.IS_SUCCESS, isSuccess);
        hmapDVO.setM_hmpMap(hmap);
 	   	responseDVO.setM_abstractDVO(hmapDVO);
        logger.debug("Exiting : " + location);
		return responseDVO;
	}

	public ResponseDVO updatePartCostList(RequestDVO requestDVO) throws ApplicationException {
		String location = CLASS_NAME + ".updatePartCostList()";
		logger.debug("\n Entering "+location);
		int result = 0;
		int count = 0;
		StringBuffer errorRecords = new StringBuffer();
		AbstractDVO absDVO = new AbstractDVO();
		ListDVO listDVO = new ListDVO();
		List<EventPartCostDVO> partCostList = new ArrayList<EventPartCostDVO>();
		if(null != requestDVO ) {
    		if(null != requestDVO.getM_userInfoDVO())
    			userInfoDVO = requestDVO.getM_userInfoDVO();
    		if(null != requestDVO.getM_abstractDVO())
    			listDVO = (ListDVO) requestDVO.getM_abstractDVO();
    	}
		partCostList = listDVO.getList();
		try {
			for(EventPartCostDVO partCost : partCostList){
				result = getJdbcTemplateObject().update(replaceSchemaNames(UPDATE_EVENT_PART_COST_LIST) 
						, new Object[]{partCost.getM_strBaseCost(), userInfoDVO.getM_strUserLogonId(), "FCEPMD1" 
					, partCost.getM_strEventName(), partCost.getM_strEventRev() , partCost.getM_strPartNo() 
					, partCost.getM_strPartColor(), partCost.getM_nSupplierNumber(), partCost.getM_strPlantLoc()});
				if(result <= 0){
					errorRecords.append((errorRecords.length() == 0) ? count : ", "+count);
				}
				count++;
			}
		} catch( Exception e){
			throwDatabaseException(e);
		}
		absDVO.setObject(errorRecords);
		responseDVO.setM_abstractDVO(absDVO);
	    logger.debug("\n Exiting "+location);
	    return responseDVO;
	}

	public String getPart(String partNumber) throws ApplicationException {
		String location = CLASS_NAME + ".getPart()";
		logger.debug("\n Entering "+location);
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		String partName = null;
		try {
			resultList = getJdbcTemplateObject().queryForList(replaceSchemaNames(GET_PART) , new Object[]{partNumber});  
			for(Map<String , Object> result : resultList){
				partName = Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.BASIC_PART_NAME_COLUMN))));
				break;
			}
		} catch( Exception e){
			throwDatabaseException(e);
		}
	    logger.debug("\n Exiting "+location);
	    return partName;
	}

	public String getEventNewPart(String partNo) throws ApplicationException {
		String location = CLASS_NAME + ".getEventNewPart()";
		logger.debug("\n Entering "+location);
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		String partName = null;
		try {
			resultList = getJdbcTemplateObject().queryForList(replaceSchemaNames(GET_EVENT_NEW_PART) , new Object[]{partNo});  
			for(Map<String , Object> result : resultList){
				partName = Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_NAME_COLUMN))));
				break;
			}
		} catch( Exception e){
			throwDatabaseException(e);
		}
	    logger.debug("\n Exiting "+location);
	    return partName;
	}

	public String getSupplier(String supplierNo) throws ApplicationException {
		String location = CLASS_NAME + ".getSupplier()";
		logger.debug("\n Entering "+location);
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		String supplierName = null;
		try {
			resultList = getJdbcTemplateObject().queryForList(replaceSchemaNames(GET_SUPPLIER) , new Object[]{supplierNo});  
			for(Map<String , Object> result : resultList){
				supplierName = Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.SUPPLIER_NAME_COLUMN))));
				break;
			}
			if(null == supplierName || supplierName.isEmpty()){
				supplierName = getUnitLevelSupplier(supplierNo);
			}
		} catch( Exception e){
			throwDatabaseException(e);
		}
	    logger.debug("\n Exiting "+location);
	    return supplierName;
	}

	public String getFieldLevelSecurityValue(RequestDVO requestDVO) throws ApplicationException {
		String location = CLASS_NAME + ".getFieldLevelSecurityValue()";
		logger.debug("\n Entering "+location);
		
		Connection connection = null;
        CallableStatement callableSt = null;
        ResultSet rs = null;
        
        HashMapDVO hmapDVO = new HashMapDVO();
        HashMap hmap = new HashMap();
        String codeDesc = null , code = null , plant = null , value = null;
		try{
			if(null != requestDVO ) {
	    		if(null != requestDVO.getM_userInfoDVO())
	    			userInfoDVO = requestDVO.getM_userInfoDVO();
	    		if(null != requestDVO.getM_abstractDVO()){
					hmapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
					hmap = hmapDVO.getM_hmpMap();
					code = (String) hmap.get(ApplicationConstantsIF.HMAP_KEY.CODE);
					codeDesc = (String) hmap.get(ApplicationConstantsIF.HMAP_KEY.CODE_DESC);
					plant = (String) hmap.get(ApplicationConstantsIF.HMAP_KEY.PLANT);
	    		}
			}
			connection = getJdbcTemplateObject().getDataSource().getConnection();

            callableSt = connection.prepareCall(replaceSchemaNames(GET_FIELD_LEVEL_SECURITY));
            callableSt.setString(1, "Event Processing");
            callableSt.setString(2, "frmEventPartSearch");
            callableSt.setString(3, userInfoDVO.getM_strCurrentRole()); 
            callableSt.setString(4, userInfoDVO.getM_strUserLogonId()); 
            callableSt.setString(5, codeDesc);
            callableSt.setString(6, code);
            callableSt.setString(7, plant);
            callableSt.registerOutParameter(8, Types.VARCHAR);
            callableSt.registerOutParameter(9, Types.VARCHAR);
            boolean results = false;
            results = callableSt.execute();
            value = callableSt.getString(8);//Should have been 9 , Issue in AS-IS
        } catch (SQLException e) {
    	   throwDatabaseException(e);
        } finally {
    	   cleanUp(connection, callableSt, rs, location);
        }
	    logger.debug("\n Exiting "+location);
	    return value;
	}

	public ResponseDVO getSelectedPartDetails(RequestDVO requestDVO) throws ApplicationException {
		String location = CLASS_NAME + ".getSelectedPartDetails()";
		logger.debug("Entered : " + location);
		
		ResponseDVO responseDVO = new ResponseDVO();
		HashMapDVO hmapDVO = new HashMapDVO();
		HashMap hmap = new  HashMap();
		List<EventApplicationDVO> fromAppList = new ArrayList<EventApplicationDVO>();
		List<EventPartCostDVO> fromCostList = new ArrayList<EventPartCostDVO>();
		List<EventApplicationDVO> toAppList = new ArrayList<EventApplicationDVO>();
		List<EventPartCostDVO> toCostList = new ArrayList<EventPartCostDVO>();
		eventPartDVO = (EventPartDVO) requestDVO.getM_abstractDVO();
		try{
			setEventPartDetails();
			toAppList = getPartAppCopyList("TO");//To and from
			fromAppList = getPartAppCopyList("FROM");//To and from
			toCostList = getPartCostCopyList("TO");//to and from
			fromCostList = getPartCostCopyList("FROM");//to and from
			
			hmap.put(ApplicationConstantsIF.HMAP_KEY.FROM_APP_LIST, fromAppList);
			hmap.put(ApplicationConstantsIF.HMAP_KEY.TO_APP_LIST, toAppList);
			hmap.put(ApplicationConstantsIF.HMAP_KEY.FROM_COST_LIST, fromCostList);
			hmap.put(ApplicationConstantsIF.HMAP_KEY.TO_COST_LIST, toCostList);
			hmap.put(ApplicationConstantsIF.HMAP_KEY.COPY_EVENT_PART, eventPartDVO);
			hmapDVO.setM_hmpMap(hmap);
			responseDVO.setM_abstractDVO(hmapDVO);
		} catch (Exception e) {
			throwDatabaseException(e);
		}
		logger.debug("Exiting : " + location);
		return responseDVO;
	}

	private List<EventPartCostDVO> getPartCostCopyList(String fromOrTo) {
		String location = CLASS_NAME + ".getPartCostCopyList()";
		logger.debug("Entered : " + location);
		EventPartCostDVO costDVO = new EventPartCostDVO();
		List<EventPartCostDVO> costList = new ArrayList<EventPartCostDVO>();
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		int rowKey = 0;
		if(null != eventPartDVO){
			
			if(null != fromOrTo && "FROM".equalsIgnoreCase(fromOrTo)){
				resultList = getJdbcTemplateObject().queryForList(GET_COST_COPY_LIST + GET_FROM_COST_COPY_LIST_WHERE_CLAUSE
						, new Object[]{eventPartDVO.getM_strEventName() , eventPartDVO.getM_intRevNum()
						, eventPartDVO.getM_strPartNumber() , eventPartDVO.getM_strPartColor() , eventPartDVO.getM_strSupplierNo()});  
			} else if(null != fromOrTo && "TO".equalsIgnoreCase(fromOrTo)){
				resultList = getJdbcTemplateObject().queryForList(GET_COST_COPY_LIST + GET_TO_COST_COPY_LIST_WHERE_CLAUSE); 
			}
			for(Map<String , Object> result : resultList){
				costDVO = new EventPartCostDVO();
				costDVO.setM_strEventName(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_NAME_COLUMN)))));
				costDVO.setM_strEventRev(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_REV_NO_COLUMN)))));
				costDVO.setM_strPartNo(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_NO_COLUMN)))));
				costDVO.setM_strPartColor(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_COLOR_CODE_COLUMN)))));
				costDVO.setM_nSupplierNumber(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.SUPPLIER_NO_COLUMN)))));
				costDVO.setM_strPlantLoc(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PLANT_LOC_CODE_COLUMN)))));
				
				costDVO.setM_dateBegEffDate((Date) result.get(ApplicationConstantsIF.APP_CONSTANTS.COST_BEG_EFF_DATE_COLUMN));
				costDVO.setM_strCategory(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.COST_CHG_CAT_CODE_COLUMN)))));
				costDVO.setM_strCostChangeCode(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.COST_CHANGE_CODE_COLUMN)))));
				costDVO.setM_strBaseCost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(((BigDecimal)result.get(ApplicationConstantsIF.APP_CONSTANTS.COST_CHANGE_AMT_COLUMN)).doubleValue()));
				costDVO.setM_dateEntryDate((Date) result.get(ApplicationConstantsIF.APP_CONSTANTS.ACT_QUOTE_EFF_DATE_COLUMN));
				costDVO.setM_nEventPartCostRowKey(++rowKey);
				costList.add(costDVO);
			}
		}
		logger.debug("Exiting : " + location);
		return costList;
	}

	private List<EventApplicationDVO> getPartAppCopyList(String fromOrTo) {
		String location = CLASS_NAME + ".getPartAppCopyList()";
		logger.debug("Entered : " + location);
		EventApplicationDVO appDVO = new EventApplicationDVO();
		List<EventApplicationDVO> appList = new ArrayList<EventApplicationDVO>();
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		DecimalFormat df = new DecimalFormat("#.####");
		if(null != eventPartDVO){
			
			if(null != fromOrTo && "TO".equalsIgnoreCase(fromOrTo)){
				resultList = getJdbcTemplateObject().queryForList(GET_APP_COPY_LIST + GET_FROM_APP_COPY_LIST_WHERE_CLAUSE
						, new Object[]{eventPartDVO.getM_strEventName() , eventPartDVO.getM_intRevNum()
						, eventPartDVO.getM_strPartNumber() , eventPartDVO.getM_strPartColor() , eventPartDVO.getM_strSupplierNo()});  
			} else if(null != fromOrTo && "FROM".equalsIgnoreCase(fromOrTo)){
				resultList = getJdbcTemplateObject().queryForList(GET_APP_COPY_LIST + GET_TO_APP_COPY_LIST_WHERE_CLAUSE); 
			}
			for(Map<String , Object> result : resultList){
				appDVO = new EventApplicationDVO();
				appDVO.setM_strEventName(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_NAME_COLUMN)))));
				appDVO.setM_intRevNo(((BigDecimal)result.get(ApplicationConstantsIF.APP_CONSTANTS.EVENT_REV_NO_COLUMN)).intValue());
				appDVO.setM_strPartNumber(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_NO_COLUMN)))));
				appDVO.setM_strPartColor(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_COLOR_CODE_COLUMN)))));
				appDVO.setM_strSupplierNumber(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.SUPPLIER_NO_COLUMN)))));
				appDVO.setM_strShipTo(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.SHIP_TO_CODE_COLUMN)))));
				appDVO.setM_strSection(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_SECTION_CODE_COLUMN)))));
				appDVO.setM_strTPlant(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.TGT_PLANT_LOC_CODE_COLUMN)))));
				appDVO.setM_strModel(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.TGT_MODEL_DEV_CODE_COLUMN)))));
				appDVO.setM_strType(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.MTC_TYPE_COLUMN)))));
				appDVO.setM_strCategory(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.MODEL_CAT_CODE_COLUMN)))));
				appDVO.setM_strShareRate(df.format(Double.valueOf(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.SHARE_RATE_PERCENT_COLUMN)))));
				appDVO.setM_strQty(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_QTY_COLUMN)));
				appDVO.setM_strIsSupply(Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.IS_DSPS)))));
				appList.add(appDVO);
			}
		}
		logger.debug("Exiting : " + location);
		
		return appList;
	}

	public boolean validateEventPartSupplier(String eventName, int revNum,
			String partNumber, String partColor, String supplierNo) throws ApplicationException {
		String location = CLASS_NAME + ".validateEventPartSupplier()";
		logger.debug("\n Entering "+location);
		boolean isExist = false;
		List<Map<String, Object>> resultList = null;
		String supplierName = null;
		try {
			resultList = getJdbcTemplateObject().queryForList(replaceSchemaNames(GET_EVENT_PART_SUPPLIER_EXIST) 
					, new Object[]{eventName , revNum , partNumber , partColor , supplierNo});  
			if(null != resultList && !resultList.isEmpty()){
				isExist = true;
			}
		} catch (Exception e) {
			throwDatabaseException(e);
		}
	    logger.debug("\n Exiting "+location);
	    return isExist;
	}

	public ResponseDVO copyEventPart(RequestDVO requestDVO) throws ApplicationException {
		String location = CLASS_NAME + ".copyEventPart()";
		logger.debug("\n Entering "+location);
	    responseDVO = new ResponseDVO();
	    HashMapDVO hashMapDVO = new HashMapDVO();
	    HashMap hmap = new HashMap();
	    EventPartDVO fromEventPartDVO = new EventPartDVO();
	    boolean isCopySuccess = false;
	    ArrayList<EventPartCostDVO> arlEventPartCostList = new ArrayList<EventPartCostDVO>();
	    ArrayList<EventApplicationDVO> arlEventApplicationList = new ArrayList<EventApplicationDVO>();
	    
	    Connection connection = null;
	    
    	try{
    		if(null != requestDVO ) {
	    		if(null != requestDVO.getM_userInfoDVO())
	    			userInfoDVO = requestDVO.getM_userInfoDVO();
	    		if(null != requestDVO.getM_abstractDVO()){
	    			hashMapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();;
	    			hmap = hashMapDVO.getM_hmpMap();
		    		eventPartDVO = (EventPartDVO) hmap.get(ApplicationConstantsIF.HMAP_KEY.NEW_EVENT_PART_DVO);
		    		fromEventPartDVO = (EventPartDVO) hmap.get(ApplicationConstantsIF.HMAP_KEY.OLD_EVENT_PART_DVO);
		    		arlEventPartCostList = (ArrayList<EventPartCostDVO>) hmap.get(ApplicationConstantsIF.HMAP_KEY.PART_COST_COPY_LIST);
		    		arlEventApplicationList = (ArrayList<EventApplicationDVO>) hmap.get(ApplicationConstantsIF.HMAP_KEY.APPLICATION_COPY_LIST);
	    		}
    		}
    		hmap.put(ApplicationConstantsIF.HMAP_KEY.SELECTED_EVENT_PART_DVO, eventPartDVO);
    		hashMapDVO.setM_hmpMap(hmap);
    		requestDVO.setM_abstractDVO(hashMapDVO);
    		
    		connection = getJdbcTemplateObject().getDataSource().getConnection();
    		connection.setAutoCommit(false);
			insertEventPart(connection);
    		if(null != returnCode && returnCode.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUCCESS_RETURN_CODE)
            		&& (null == returnMessage || returnMessage.trim().isEmpty())){
    			isCopySuccess = copyApplications(connection , arlEventApplicationList);
    			if(isCopySuccess){
    				isCopySuccess = copyEventPartCost(connection , arlEventPartCostList);
    				if(isCopySuccess){
    					connection.commit();
    				} else
    					connection.rollback();
    			} else {
    				connection.rollback();
    			}
    		} else {
    			connection.rollback();
    		}
        }catch (Exception e) {
        	throwDatabaseException(e);
        } finally {
        	cleanUp(connection, null, null, location);
        }
        hmap = new HashMap();
        hmap.put(ApplicationConstantsIF.APP_CONSTANTS.RETURN_MESSAGE, returnMessage);
        hmap.put(ApplicationConstantsIF.APP_CONSTANTS.IS_SUCCESS, isCopySuccess);
        hashMapDVO.setM_hmpMap(hmap);
 	   	responseDVO.setM_abstractDVO(hashMapDVO);
        logger.debug("Exiting : " + location);
		return responseDVO;
	}

	private boolean copyEventPartCost(Connection connection , ArrayList<EventPartCostDVO> arlEventPartCostList) throws SQLException, ApplicationException {
		String location = CLASS_NAME + ".copyEventPartCost()";
		logger.debug("Entered : " + location);
		
		boolean returnFlag = false;
		int[] resultArray = new int[]{}; 
	    PreparedStatement pstmt = null;
	    try{
	    	pstmt = connection.prepareStatement(replaceSchemaNames(COPY_PART_COST));
	    	pstmt.setString(1, Utility.trimStringValue(eventPartDVO.getM_strEventName()));
	    	pstmt.setInt(2, eventPartDVO.getM_intRevNum());
	    	pstmt.setString(3,  Utility.trimStringValue(eventPartDVO.getM_strPartNumber()));
	    	pstmt.setString(4, Utility.trimStringValue(eventPartDVO.getM_strPartColor()));
	    	pstmt.setString(5, Utility.trimStringValue(eventPartDVO.getM_strSupplierNo()));
	    	pstmt.setString(12, userInfoDVO.getM_strUserLogonId());
	    	pstmt.setString(13 ,"FCEPM1D2");
			for(EventPartCostDVO partCostDVO : arlEventPartCostList) {
				pstmt.setString(6, Utility.convertNullToBlank(Utility.trimStringValue(partCostDVO.getM_strPlantLoc())));
				pstmt.setDate(7, new java.sql.Date(partCostDVO.getM_dateBegEffDate().getTime()));
				pstmt.setString(8, Utility.convertNullToBlank(Utility.trimStringValue(partCostDVO.getM_strCategory())));
				pstmt.setString(9, Utility.convertNullToBlank(Utility.trimStringValue(partCostDVO.getM_strCostChangeCode())));
				pstmt.setDouble(10, Double.parseDouble(partCostDVO.getM_strBaseCost()));
				pstmt.setDate(11, new java.sql.Date(partCostDVO.getM_dateEntryDate().getTime()));
				pstmt.addBatch();
				
			}
			resultArray = pstmt.executeBatch();
			returnFlag = Utility.checkBatchSuccess(resultArray);
	    } catch(SQLException sqlEx){
	    	throw sqlEx;
	    } finally {
	    	cleanUp(null, pstmt, null, location);
	    }
        logger.debug("Exiting : " + location);
		return returnFlag;
	}

	private boolean copyApplications(Connection connection, ArrayList<EventApplicationDVO> arlEventApplicationList) throws SQLException, ApplicationException {
		String location = CLASS_NAME + ".copyApplications()";
		logger.debug("Entered : " + location);
		
		boolean result = true;
	    CallableStatement callableSt = null;
	    
		try{
			callableSt = connection.prepareCall(replaceSchemaNames(COPY_EVENT_APPLICATION));
            callableSt.setString(1, Utility.trimStringValue(eventPartDVO.getM_strEventName()));
            callableSt.setInt(2, eventPartDVO.getM_intRevNum());
            callableSt.setString(3, Utility.trimStringValue(eventPartDVO.getM_strPartNumber()));
            callableSt.setString(4, Utility.trimStringValue(eventPartDVO.getM_strPartColor()));
            callableSt.setString(5, Utility.trimStringValue(eventPartDVO.getM_strSupplierNo()));
            callableSt.setString(16, "FCEPM1D2");
            callableSt.setString(17, userInfoDVO.getM_strUserLogonId());
            callableSt.registerOutParameter(18, Types.VARCHAR);
            callableSt.registerOutParameter(19, Types.VARCHAR);
            
            for(EventApplicationDVO appDVO : arlEventApplicationList) {
	            callableSt.setString(6, Utility.convertNullToBlank(Utility.trimStringValue(appDVO.getM_strShipTo()))); 
	            callableSt.setString(7, Utility.convertNullToBlank(Utility.trimStringValue(appDVO.getM_strSection())));
	            callableSt.setString(8, Utility.convertNullToBlank(Utility.trimStringValue(appDVO.getM_strTPlant()))); 
	            callableSt.setString(9, Utility.convertNullToBlank(Utility.trimStringValue(appDVO.getM_strModel()))); 
	            callableSt.setString(10, Utility.convertNullToBlank(Utility.trimStringValue(appDVO.getM_strType())));
	            callableSt.setString(11, Utility.convertNullToBlank(Utility.trimStringValue(appDVO.getM_strOption()))); 
	            callableSt.setString(12, Utility.convertNullToBlank(Utility.trimStringValue(appDVO.getM_strCategory()))); 
	            callableSt.setString(13, appDVO.getM_strShareRate()); 
	            callableSt.setString(14, appDVO.getM_strQty());
	            
	            //Commented below line as it will be moved with Purchase Changes.
	            callableSt.setString(15, "");
	            callableSt.execute();
	            returnCode = callableSt.getString(18);
	            returnMessage = callableSt.getString(19);
	            if(null != returnCode && returnCode.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUCCESS_RETURN_CODE)
	            		&& (null == returnMessage || returnMessage.trim().isEmpty())){
	            	result = true;
	            } else {
	            	result = false;
	            	break;
	            }
            }
		} catch (SQLException e) {
     	   throw e;
        } finally {
     	   cleanUp(null, callableSt, null, location);
        }
        logger.debug("Exiting : " + location);
		return result;
	}

	public ResponseDVO findEventParts(RequestDVO requestDVO) throws ApplicationException {
		String location = CLASS_NAME + ".findEventParts()";
		logger.debug("Entered : " + location);
		responseDVO = new ResponseDVO();
		ListDVO listDVO = new ListDVO();
		String partNo = null , partName = null;
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		PartLookupDVO partDVO = new PartLookupDVO();
		PartLookupDVO partDetailDVO = new PartLookupDVO();
		partDVO = (PartLookupDVO) requestDVO.getM_abstractDVO();
		List<PartLookupDVO> arlPartList = new ArrayList<PartLookupDVO>();
		try {
			if(null != partDVO){
				partNo = Utility.convertNullToBlank(Utility.trimStringValue(partDVO.getM_strPartNo()));
				partNo = "".equalsIgnoreCase(partNo) ? "%" : partNo;
				partName = Utility.convertNullToBlank(Utility.trimStringValue(partDVO.getM_strPartName()));
				partName = "".equalsIgnoreCase(partName) ? "%" : partName;
				String lookupPartQuery = LOOKUP_EVENT_PARTS.replace("|!BASE_TABLE|", partDVO.getM_strBaseTable());
				resultList = getJdbcTemplateObject().queryForList(replaceSchemaNames(lookupPartQuery) 
						, new Object[]{Utility.convertNullToBlank(Utility.trimStringValue(partDVO.getM_strEventName())) , partDVO.getM_intRevNo()
						, partNo , partName
						,Utility.convertNullToBlank(Utility.trimStringValue(partDVO.getM_strEventName())) , partDVO.getM_intRevNo()
						, partNo , partName});  
				for(Map<String , Object> result : resultList){
					partDetailDVO = new PartLookupDVO();
					partDetailDVO.setM_strPartNo(Utility.convertNullToBlank(
							Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_NO_COLUMN)))));
					partDetailDVO.setM_strPartName(Utility.convertNullToBlank(
							Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_NAME_COLUMN)))));
					arlPartList.add(partDetailDVO);
				}
			}
		} catch (Exception e) {
			throwDatabaseException(e);
		}
		listDVO.setList(arlPartList);
		responseDVO.setM_abstractDVO(listDVO);
		logger.debug("Exiting : " + location);
		return responseDVO;
	}
	
	public ResponseDVO findParts(RequestDVO requestDVO) throws ApplicationException {
		String location = CLASS_NAME + ".findParts()";
		logger.debug("Entered : " + location);
		responseDVO = new ResponseDVO();
		ListDVO listDVO = new ListDVO();
		String partNo = null , partName = null;
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		PartLookupDVO partDVO = new PartLookupDVO();
		PartLookupDVO partDetailDVO = new PartLookupDVO();
		partDVO = (PartLookupDVO) requestDVO.getM_abstractDVO();
		List<PartLookupDVO> arlPartList = new ArrayList<PartLookupDVO>();
		try {
			if(null != partDVO){
				partNo = Utility.convertNullToBlank(Utility.trimStringValue(partDVO.getM_strPartNo()));
				partNo = "".equalsIgnoreCase(partNo) ? "%" : partNo;
				partName = Utility.convertNullToBlank(Utility.trimStringValue(partDVO.getM_strPartName()));
				partName = "".equalsIgnoreCase(partName) ? "%" : partName;
				resultList = getJdbcTemplateObject().queryForList(replaceSchemaNames(LOOKUP_PARTS) 
						, new Object[]{partNo , partName, partNo , partName});  
				for(Map<String , Object> result : resultList){
					partDetailDVO = new PartLookupDVO();
					partDetailDVO.setM_strPartNo(Utility.convertNullToBlank(
							Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_NO_COLUMN)))));
					partDetailDVO.setM_strPartName(Utility.convertNullToBlank(
							Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PART_NAME_COLUMN)))));
					arlPartList.add(partDetailDVO);
				}
			}
		} catch (Exception e) {
			throwDatabaseException(e);
		}
		listDVO.setList(arlPartList);
		responseDVO.setM_abstractDVO(listDVO);
		logger.debug("Exiting : " + location);
		return responseDVO;
	}

	public ResponseDVO findEventSuppliers(RequestDVO requestDVO) throws ApplicationException {
		String location = CLASS_NAME + ".findEventSuppliers()";
		logger.debug("Entered : " + location);
		responseDVO = new ResponseDVO();
		ListDVO listDVO = new ListDVO();
		String supplierNo = null , supplierName = null;
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		SupplierLookupDVO supplierDVO = new SupplierLookupDVO();
		SupplierLookupDVO supplierDetailDVO = new SupplierLookupDVO();
		supplierDVO = (SupplierLookupDVO) requestDVO.getM_abstractDVO();
		List<SupplierLookupDVO> arlSupplierList = new ArrayList<SupplierLookupDVO>();
		try {
			if(null != supplierDVO){
				supplierNo = Utility.convertNullToBlank(Utility.trimStringValue(supplierDVO.getM_strSupplierNo()));
				supplierNo = "".equalsIgnoreCase(supplierNo) ? "%" : supplierNo;
				supplierName = Utility.convertNullToBlank(Utility.trimStringValue(supplierDVO.getM_strSupplierName()));
				supplierName = "".equalsIgnoreCase(supplierName) ? "%" : supplierName;
				String lookupSupplierQuery = LOOKUP_EVENT_SUPPLIER.replace("|!BASE_TABLE|", supplierDVO.getM_strBaseTable());
				resultList = getJdbcTemplateObject().queryForList(replaceSchemaNames(lookupSupplierQuery) 
						, new Object[]{Utility.convertNullToBlank(Utility.trimStringValue(supplierDVO.getM_strEventName())) , supplierDVO.getM_intRevNo()
						, supplierNo , supplierName});  
				for(Map<String , Object> result : resultList){
					supplierDetailDVO = new SupplierLookupDVO();
					supplierDetailDVO.setM_strSupplierNo(Utility.convertNullToBlank(
							Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.SUPPLIER_NO_COLUMN)))));
					supplierDetailDVO.setM_strSupplierName(Utility.convertNullToBlank(
							Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.SUPPLIER_NAME_COLUMN)))));
					arlSupplierList.add(supplierDetailDVO);
				}
			}
		} catch (Exception e) {
			throwDatabaseException(e);
		}
		listDVO.setList(arlSupplierList);
		responseDVO.setM_abstractDVO(listDVO);
		logger.debug("Exiting : " + location);
		return responseDVO;
	}
	
	public ResponseDVO findSuppliers(RequestDVO requestDVO) throws ApplicationException {
		String location = CLASS_NAME + ".findSuppliers()";
		logger.debug("Entered : " + location);
		responseDVO = new ResponseDVO();
		ListDVO listDVO = new ListDVO();
		String supplierNo = null , supplierName = null;
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		SupplierLookupDVO supplierDVO = new SupplierLookupDVO();
		SupplierLookupDVO supplierDetailDVO = new SupplierLookupDVO();
		supplierDVO = (SupplierLookupDVO) requestDVO.getM_abstractDVO();
		List<SupplierLookupDVO> arlSupplierList = new ArrayList<SupplierLookupDVO>();
		try {
			if(null != supplierDVO){
				supplierNo = Utility.convertNullToBlank(Utility.trimStringValue(supplierDVO.getM_strSupplierNo()));
				supplierNo = "".equalsIgnoreCase(supplierNo) ? "%" : supplierNo;
				supplierName = Utility.convertNullToBlank(Utility.trimStringValue(supplierDVO.getM_strSupplierName()));
				supplierName = "".equalsIgnoreCase(supplierName) ? "%" : supplierName;
				resultList = getJdbcTemplateObject().queryForList(replaceSchemaNames(LOOKUP_SUPPLIER) 
						, new Object[]{supplierNo , supplierName});  
				for(Map<String , Object> result : resultList){
					supplierDetailDVO = new SupplierLookupDVO();
					supplierDetailDVO.setM_strSupplierNo(Utility.convertNullToBlank(
							Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.SUPPLIER_NO_COLUMN)))));
					supplierDetailDVO.setM_strSupplierName(Utility.convertNullToBlank(
							Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.SUPPLIER_NAME_COLUMN)))));
					arlSupplierList.add(supplierDetailDVO);
				}
			}
		} catch (Exception e) {
			throwDatabaseException(e);
		}
		listDVO.setList(arlSupplierList);
		responseDVO.setM_abstractDVO(listDVO);
		logger.debug("Exiting : " + location);
		return responseDVO;
	}

	public boolean createNewPart(RequestDVO requestDVO) throws ApplicationException {
		String location = CLASS_NAME + ".createNewPart()";
		logger.debug("\n Entering "+location);
		boolean isSuccess = false;
		PartLookupDVO partDVO = new PartLookupDVO();
		if(null != requestDVO ) {
    		if(null != requestDVO.getM_userInfoDVO())
    			userInfoDVO = requestDVO.getM_userInfoDVO();
    		if(null != requestDVO.getM_abstractDVO())
    			partDVO = (PartLookupDVO) requestDVO.getM_abstractDVO();
		}
		try {
			int result = getJdbcTemplateObject().update(replaceSchemaNames(INSERT_NEW_PART) 
					, new Object[]{partDVO.getM_strPartNo() , partDVO.getM_strPartName() , userInfoDVO.getM_strUserLogonId() , "FCEPND1"}); 
			if(result > 0){
				isSuccess = true;
			}
		} catch (Exception e) {
			throwDatabaseException(e);
		}
	    logger.debug("\n Exiting "+location);
	    return isSuccess;
	}

	public ResponseDVO freezeCheck(RequestDVO requestDVO) throws ApplicationException {
		String location = CLASS_NAME + ".getUnitLevelSupplier()";
		logger.debug("\n Entering "+location);
		HashMap<String , Boolean> checkFlagMap =  new HashMap<String, Boolean>();
		HashMapDVO hmapDVO = new HashMapDVO();
		responseDVO = new ResponseDVO();
		try{
			if(null != requestDVO ) {
	    		if(null != requestDVO.getM_userInfoDVO())
	    			userInfoDVO = requestDVO.getM_userInfoDVO();
	    		if(null != requestDVO.getM_abstractDVO()){
					eventPartDVO = (EventPartDVO)requestDVO.getM_abstractDVO();
			    	checkFlagMap = freezeCheck(eventPartDVO);
	    		}
			}
		} catch (Exception e) {
			throwDatabaseException(e);
		}
		hmapDVO.setM_hmpMap(checkFlagMap);
		responseDVO.setM_abstractDVO(hmapDVO);
		logger.debug("\n Exiting "+location);
		return responseDVO;
	}
	
	public String getUnitLevelSupplier(String supplierNo) throws ApplicationException{
		String location = CLASS_NAME + ".getUnitLevelSupplier()";
		logger.debug("\n Entering "+location);
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		String supplierName = null;
		try {
			if(null == supplierName || supplierName.isEmpty()){
				resultList = getJdbcTemplateObject().queryForList(replaceSchemaNames(GET_UNIT_LEVEL_SUPPLIER) , new Object[]{supplierNo});  
				for(Map<String , Object> result : resultList){
					supplierName = Utility.convertNullToBlank(
							Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.CODE_DESC_TEXT_COLUMN))));
					break;
				}
			}
		} catch (Exception e) {
			throwDatabaseException(e);
		}
	    logger.debug("\n Exiting "+location);
	    return supplierName;
	}
}

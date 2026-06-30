/**
 * 
 */
package com.honda.cart2.dataaccess.eventprocessing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager; import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import com.honda.cart2.common.dataaccess.DAOHelper;
import com.honda.cart2.common.dvo.HashMapDVO;
import com.honda.cart2.common.dvo.ListDVO;
import com.honda.cart2.common.dvo.RequestDVO;
import com.honda.cart2.common.dvo.ResponseDVO;
import com.honda.cart2.common.dvo.UserInfoDVO;
import com.honda.cart2.common.exception.ApplicationException;
import com.honda.cart2.common.util.ApplicationConstantsIF;
import com.honda.cart2.common.util.Utility;
import com.honda.cart2.dataaccess.eventcreation.EventDVO;
import com.honda.cart2.dataaccess.report.ReportSubmitDVO;

/**
 * @author VCC89569
 *
 */
@Component
public class EventProcessingDAO extends DAOHelper implements EventProcessingSQLIF{
	private String CLASS_NAME = EventProcessingDAO.class.getName();
    private ResponseDVO responseDVO = null;
    private EventPartDVO eventPartDVO = null;
    private String returnCode = null;
    private String returnMessage = null;
    private Logger logger = LogManager.getLogger(EventProcessingDAO.class);
    
    
    public ResponseDVO populateDropDown() throws ApplicationException {
        String location = CLASS_NAME + ".populateDropdowns()";
        logger.debug("Entered : " + location);
        responseDVO = new ResponseDVO();
        
        ArrayList arlEventNameList = new ArrayList();
        ArrayList arlHamPlantList = new ArrayList();
        ArrayList arlProcGrpList = new ArrayList();
        ArrayList arlPaymentCurrList = new ArrayList();
        ArrayList arlDesignSectionList = new ArrayList();
        ArrayList arlCarryExclusiveList = new ArrayList();
        ArrayList arlCostCategoryList = new ArrayList();
        
       
        try{
        	arlEventNameList = (ArrayList) getJdbcTemplateObject().queryForList(EventProcessingSQLIF.EVENT_NAME_DD);        	
        	arlHamPlantList = (ArrayList) getJdbcTemplateObject().queryForList(replaceSchemaNames(EventProcessingSQLIF.HAM_PLANT_DD));
        	arlProcGrpList = (ArrayList) getJdbcTemplateObject().queryForList(replaceSchemaNames(EventProcessingSQLIF.PROC_GRP_DD));
        	arlPaymentCurrList = (ArrayList) getJdbcTemplateObject().queryForList(replaceSchemaNames(EventProcessingSQLIF.PAYMENT_CURR_DD));
        	arlDesignSectionList = (ArrayList) getJdbcTemplateObject().queryForList(replaceSchemaNames(EventProcessingSQLIF.DESIGN_SECTION_DD));
        	arlCarryExclusiveList = (ArrayList) getJdbcTemplateObject().queryForList(replaceSchemaNames(EventProcessingSQLIF.CARRY_EXCLUSIVE_DD));
        	arlCostCategoryList = (ArrayList) getJdbcTemplateObject().queryForList(replaceSchemaNames(EventProcessingSQLIF.COST_CATEGORY_DD));
        	
            HashMap hMap = new HashMap();
            hMap.put(ApplicationConstantsIF.HMAP_KEY.EVENT_NAME,arlEventNameList);
            hMap.put(ApplicationConstantsIF.HMAP_KEY.HAM_PLANT,arlHamPlantList);
            hMap.put(ApplicationConstantsIF.HMAP_KEY.PROC_GRP,arlProcGrpList);
            hMap.put(ApplicationConstantsIF.HMAP_KEY.PAYMENT_CURR,arlPaymentCurrList);
            hMap.put(ApplicationConstantsIF.HMAP_KEY.DESIGN_SECT,arlDesignSectionList);
            hMap.put(ApplicationConstantsIF.HMAP_KEY.CARRY_EXCLUSIVE,arlCarryExclusiveList);
            hMap.put(ApplicationConstantsIF.HMAP_KEY.COST_CATEGORY,arlCostCategoryList);
            
            HashMapDVO hashMapDVO = new HashMapDVO();
            hashMapDVO.setM_hmpMap(hMap);
            responseDVO.setM_abstractDVO(hashMapDVO);
        } catch (Exception sqlException) {
            
        } finally {
        }
        logger.debug("Exiting : " + location);
        return responseDVO;
    }
    
    
	public ResponseDVO findEventPartList(RequestDVO requestDVO) throws ApplicationException{
		
		String location = CLASS_NAME + ".findEventPartList()";
		logger.debug("Entered : " + location);
		
		Connection connection = null;
        CallableStatement callableSt = null;
        ResultSet rs = null;
        
        responseDVO = new ResponseDVO();
        HashMapDVO hMapDVO = new HashMapDVO(); 
        ArrayList arlEventPartList = new ArrayList();
        HashMap<String , Boolean> checkFlagMap =  new HashMap<String, Boolean>();
        HashMap<String , Object> finalMap = new HashMap<String, Object>();
        
        try{
        	eventPartDVO = (EventPartDVO)requestDVO.getM_abstractDVO();
        	checkFlagMap = freezeCheck(eventPartDVO);
        	
        	final String procedureCall = replaceSchemaNames("{CALL --PROC_SCHEMA--.FCS623P(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}");
        	
            connection = getJdbcTemplateObject().getDataSource().getConnection();

            callableSt = connection.prepareCall(procedureCall);
            callableSt.setString(1, eventPartDVO.getM_strEventName());
            callableSt.setInt(2, eventPartDVO.getM_intRevNum());
            callableSt.setString(3, eventPartDVO.getM_strPartNumber());
            callableSt.setString(4, eventPartDVO.getM_strSupplierNo());
            callableSt.setString(5, eventPartDVO.getM_strRptCurr());
            callableSt.setString(6, eventPartDVO.getM_strPmtCurr());
            callableSt.setString(7, eventPartDVO.getM_strProcGroup());
            callableSt.setString(8, "");
            callableSt.setString(9, eventPartDVO.getM_strPlantCode()); 
            callableSt.setString(10, eventPartDVO.getM_strPartSectCode());
            callableSt.setString(11, (eventPartDVO.isM_boolViewAppsFlag() ? "Y" : "N"));
            callableSt.setString(12, (eventPartDVO.isM_boolViewCostFlag() ? "Y" : "N"));
            callableSt.setString(13, (eventPartDVO.isM_boolViewCostFlag() ? "Y" : "N"));
            callableSt.setString(14, "FCEPMS1");
            //callableSt.setString(15, "MMT0323"); //TODO: replace mmt id with logged in user id
            callableSt.setString(15, requestDVO.getM_userInfoDVO().getM_strUserLogonId()); //TODO: replace mmt id with logged in user id
            callableSt.registerOutParameter(16, Types.VARCHAR);
            callableSt.registerOutParameter(17, Types.VARCHAR);
            boolean results = false;
            results = callableSt.execute();
            EventPartDVO eventPartDVO =  null;
			int rscount = -1;
		    do {
		       if (results) {
		    	  rs = callableSt.getResultSet();
		          while(rs.next()) {
		        	  eventPartDVO = new EventPartDVO();
		        	  eventPartDVO.setM_strEventName(rs.getString(1).trim());
		        	  eventPartDVO.setM_intRevNum(rs.getInt(2));
		        	  eventPartDVO.setM_strPartNumber(rs.getString(3).trim());
		        	  eventPartDVO.setM_strPartColor(rs.getString(4).trim());
		        	  eventPartDVO.setM_strPartName(rs.getString(11).trim());
		        	  eventPartDVO.setM_strSupplierNo(rs.getString(5).trim());
		        	  eventPartDVO.setM_strSupplierName(rs.getString(12).trim());
		        	  eventPartDVO.setM_strProcGroup(rs.getString(8).trim());
		        	  eventPartDVO.setM_strCarryExcl(rs.getString(7).trim());
		        	  eventPartDVO.setM_strDCLevel(rs.getString(6).trim());
		        	  eventPartDVO.setM_strRptCurr(rs.getString(9).trim());
		        	  eventPartDVO.setM_strPmtCurr(rs.getString(10).trim());
		        	  arlEventPartList.add(eventPartDVO);
	              }
		          rs.close();
		          break;
		       } else {
		    	   rscount = callableSt.getUpdateCount();
		       }
		       results = callableSt.getMoreResults();
		    } while (results || rscount != -1);
		    
		    finalMap.put(ApplicationConstantsIF.HMAP_KEY.FREEZE_CHECK_FLAGS, checkFlagMap);
		    finalMap.put(ApplicationConstantsIF.HMAP_KEY.EVENT_PART_LIST, arlEventPartList);
		    hMapDVO.setM_hmpMap(finalMap);
           }catch (SQLException e) {

           e.printStackTrace();

           } finally {
        	   cleanUp(connection, callableSt, rs, location);
           }
           responseDVO.setM_abstractDVO(hMapDVO);
	    logger.debug("Exiting : " + location);
        return responseDVO;
	}
	
	private HashMap<String, Boolean> freezeCheck(EventPartDVO eventPartDVO) {
		String location = CLASS_NAME + ".freezeCheck()";
		logger.debug("Entered : " + location);
		HashMap<String , Boolean> checkFlagMap =  new HashMap<String, Boolean>();
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		String scode = null;
		if(null != eventPartDVO){
			if(null != eventPartDVO.getM_strEventName() && !eventPartDVO.getM_strEventName().trim().isEmpty()){
				resultList = getJdbcTemplateObject().queryForList(EventProcessingSQLIF.FREEZE_CODE_CHECK , new Object[]{eventPartDVO.getM_strEventName() , eventPartDVO.getM_intRevNum()});  
				for(Map<String , Object> result : resultList){
					scode = String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.UPD_ACTIVITY_CODE_COLUMN));
					if(null != scode){
						scode = scode.trim();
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
	
public ResponseDVO addNewEventPart(RequestDVO requestDVO) throws ApplicationException{
		
		String location = CLASS_NAME + ".addNewEventPart()";
        responseDVO = new ResponseDVO();
        ListDVO listDVO = new ListDVO();
        eventPartDVO = (EventPartDVO)requestDVO.getM_abstractDVO();
        ArrayList arlEventList = new ArrayList();
        
            responseDVO.setM_abstractDVO(listDVO);
        
        
        return responseDVO;
		
	}

public boolean updateEventPart(RequestDVO requestDVO) throws ApplicationException{
	
	String location = CLASS_NAME + ".updateEventPart()";
	logger.debug("\n Entering "+location);
	int result = 0;
	boolean isSuccess = false;
	
	Map<String, Object> parameters = new HashMap<String, Object>();
	eventPartDVO = (EventPartDVO)requestDVO.getM_abstractDVO();
	parameters.put("eventName", eventPartDVO.getM_strEventName());
	parameters.put("eventRevNo", eventPartDVO.getM_intRevNum());
	parameters.put("partNo", eventPartDVO.getM_strPartNumber());
	parameters.put("partColorCode", eventPartDVO.getM_strPartColor());
	parameters.put("supplierNo", eventPartDVO.getM_strSupplierNo());
	parameters.put("procSectCode", eventPartDVO.getM_strProcGroup());
	parameters.put("partStageCode", ""); //TODO: Do not know where does Part Stage code comes from

	result = getJdbcTemplateObject().update(replaceSchemaNames(EventProcessingSQLIF.UPDATE_EVENT_PART_DETAILS) , parameters );
	if(result > 0){
		isSuccess = true;
	}
    logger.debug("\n Exiting "+location);
    return isSuccess;
}

public boolean deleteEventPart(RequestDVO requestDVO) throws ApplicationException{
	
	String location = CLASS_NAME + ".deleteEventPart()";
	logger.debug("\n Entering "+location);
	
	Connection conn = null;
	CallableStatement cstmt = null;
	int result = 0;
	boolean isSuccess = false;
    try{
    	eventPartDVO = (EventPartDVO)requestDVO.getM_abstractDVO();

    	final String procedureCall = replaceSchemaNames("{CALL --PROC_SCHEMA--.FCS602P(?, ?, ?, ?, ?, ?, ?, ?)}");
    	
        conn = getJdbcTemplateObject().getDataSource().getConnection();

        cstmt = conn.prepareCall(procedureCall);
        cstmt.setString(1, eventPartDVO.getM_strEventName());
        cstmt.setInt(2, eventPartDVO.getM_intRevNum());
        cstmt.setString(3, eventPartDVO.getM_strPartNumber());
        cstmt.setString(4, eventPartDVO.getM_strPartColor()); //TODO: set to "NULL"
        cstmt.setString(5, eventPartDVO.getM_strSupplierNo());
        //cstmt.setString(6, "MMT0323"); //TODO: replace mmt id with logged in user id
        cstmt.setString(6, requestDVO.getM_userInfoDVO().getM_strUserLogonId()); //TODO: replace mmt id with logged in user id
        cstmt.registerOutParameter(7, Types.VARCHAR);
        cstmt.registerOutParameter(8, Types.VARCHAR);
        result = cstmt.executeUpdate();
	    isSuccess = true;
       }catch (SQLException e) {
    	   e.printStackTrace();
       } finally {
    	   cleanUp(conn, cstmt, null, location);
       }
    logger.debug("\n Exiting "+location);
    return isSuccess;
	}

public ResponseDVO getEventPartDetails(RequestDVO requestDVO) throws ApplicationException{
	
	String location = CLASS_NAME + ".getEventPartDetails()";
    responseDVO = new ResponseDVO();
    ListDVO listDVO = new ListDVO();
    List<EventPartCostDVO> arlEventPartCostOutList = new ArrayList<EventPartCostDVO>();
    responseDVO.setM_abstractDVO(listDVO);
    logger.debug("\n Exiting getEventPartDetails()");
    return responseDVO;
	
}

public boolean updateReviewCostChangeMPCEData(RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering updateReviewCostChangeMPCEData()");
	int m_strMPCE_status=0;
	String location = CLASS_NAME + ".updateReviewCostChangeMPCEData()";
	HashMap hmpReviewCostMap = new HashMap();
    HashMapDVO hmpMapDVO = (HashMapDVO)requestDVO.getM_abstractDVO();
    hmpReviewCostMap  = hmpMapDVO.getM_hmpMap();
	EventPartCostDVO inDVO = new EventPartCostDVO();
	List<ReviewEventCostChangesDVO> m_lReviewEventCostChgList = new ArrayList<ReviewEventCostChangesDVO>();
	m_lReviewEventCostChgList = (ArrayList<ReviewEventCostChangesDVO>)hmpReviewCostMap.get(ApplicationConstantsIF.HMAP_KEY.REVIEW_COST_CHANGES_DT);
	logger.debug("\n In Between updateReviewCostChangeMPCEData()");
	System.out.println("updateReviewCostChangeMPCEData");
	logger.debug("\n In Between updateReviewCostChangeMPCEData()");
	System.out.println("updateReviewCostChangeMPCEData");

	
	
	
	inDVO = (EventPartCostDVO)hmpReviewCostMap.get(ApplicationConstantsIF.HMAP_KEY.SELECTED_EVENT_PART_COST_DVO);
	int counter = 0;
	boolean isSuccess = false;
    updateMCCCodeIfChanged(inDVO, m_lReviewEventCostChgList,requestDVO.getM_userInfoDVO().getM_strUserLogonId());
	
	//call SP
	//code starts For Connection object

    
    final String procedureCall = replaceSchemaNames("{call --PROC_SCHEMA--.FCS616P(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}");
    
    Connection connection = null;
    CallableStatement callableSt = null;
    try{
    	connection = getJdbcTemplateObject().getDataSource().getConnection();
    	callableSt = connection.prepareCall(procedureCall);
        callableSt.setString(1, inDVO.getM_strEventName());
        logger.debug("Event NAme : "+inDVO.getM_strEventName());
        callableSt.setBigDecimal(2, inDVO.getM_bigEventRev());
        logger.debug("Event Rev : "+inDVO.getM_bigEventRev());
        callableSt.setString(3, inDVO.getM_strPartNo() != null ? inDVO.getM_strPartNo() : "");
        logger.debug("Part No : "+inDVO.getM_strPartNo());
        callableSt.setString(4, inDVO.getM_strPartColor() != null ? inDVO.getM_strPartColor() : "");
        logger.debug("Part Color : "+inDVO.getM_strPartColor());
        callableSt.setString(5, inDVO.getM_nSupplierNumber() != null ? inDVO.getM_nSupplierNumber() : "");
        logger.debug("Supplier No : "+inDVO.getM_nSupplierNumber());
        callableSt.setString(6, inDVO.getM_strPlantLoc() != null ? inDVO.getM_strPlantLoc() : "");
        logger.debug("Plant Loc : "+inDVO.getM_strPlantLoc());
        callableSt.setBigDecimal(7, inDVO.getM_strBaseCost() != null ? new BigDecimal(inDVO.getM_strBaseCost()) : new BigDecimal(0));
        logger.debug("Begining Cost Revi : "+inDVO.getM_strBaseCost());
        BigDecimal nbAdjAmt = new BigDecimal(Utility.isStringNullOrEmpty(inDVO.getM_strAdjAmtReview()) ? "0" : inDVO.getM_strAdjAmtReview());
        logger.debug("Adjstment Amount : "+nbAdjAmt);
        callableSt.setBigDecimal(8, nbAdjAmt != null ? nbAdjAmt : new BigDecimal(0));
        callableSt.setString(9, inDVO.getM_strAcCommentText() != null ? inDVO.getM_strAcCommentText() : "");
        logger.debug("Adjstment Comment : "+inDVO.getM_strAcCommentText());
        int setterMccParam = 9;
        int setterDtParam = 187;
        int setterCstParam = 306;
        for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
	    		counter++;
	    		if(counter <= 29){
	    			callableSt.setBigDecimal(++setterMccParam, costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
	logger.debug("\n mcc param "+setterMccParam+ " Cost change amount :"+costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
	    			
	callableSt.setString(++setterMccParam, costChangesDVO.getM_strCostChangeCode() != null ? costChangesDVO.getM_strCostChangeCode() : "");
	logger.debug("\n mcc param "+setterMccParam+ " Cost change Code :"+costChangesDVO.getM_strCostChangeCode() != null ? costChangesDVO.getM_strCostChangeCode() : "");    			
	    			
	callableSt.setString(++setterMccParam, costChangesDVO.getM_strComment() != null ? costChangesDVO.getM_strComment() : "");
	logger.debug("\n mcc param "+setterMccParam+ " Comment : "+costChangesDVO.getM_strComment() != null ? costChangesDVO.getM_strComment() : "");
	
	callableSt.setDate(++setterDtParam, (Date) ((Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) != null ? (Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) : null));
	logger.debug("\n mcc param "+setterDtParam+ " Actual Date : "+(Date) ((Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) != null ? (Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) : null));
	
	callableSt.setDate(++setterDtParam, (Date) ((Utility.convertStringToSqlDate(costChangesDVO.getM_strNewQuoteDate(), "MM/dd/yyyy")) != null ? (Utility.convertStringToSqlDate(costChangesDVO.getM_strNewQuoteDate(), "MM/dd/yyyy")) : null));
	logger.debug("\n mcc param "+setterDtParam+ " New Date : "+(Date) ((Utility.convertStringToSqlDate(costChangesDVO.getM_strNewQuoteDate(), "MM/dd/yyyy")) != null ? (Utility.convertStringToSqlDate(costChangesDVO.getM_strNewQuoteDate(), "MM/dd/yyyy")) : null));
	
	callableSt.setString(++setterCstParam, costChangesDVO.getM_strCostChangeCode() != null ? costChangesDVO.getM_strCostChangeCode() : "");
	    		}else
	    			break;
    	}
        
        for (int i = counter; i < 29; i++) {
        	callableSt.setBigDecimal(++setterMccParam, new BigDecimal(0.0000));
			callableSt.setString(++setterMccParam, "");
			callableSt.setString(++setterMccParam, "");
        	callableSt.setDate(++setterDtParam, (Date)null);
        	callableSt.setDate(++setterDtParam, (Date)null);
        	callableSt.setString(++setterCstParam, "");
		}
        
        counter = 0;
        setterMccParam = 96;
        setterDtParam = 245;
        m_lReviewEventCostChgList = (ArrayList<ReviewEventCostChangesDVO>)hmpReviewCostMap.get(ApplicationConstantsIF.HMAP_KEY.REVIEW_PURCHASE_COST_CHANGES_DT);
        for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
	    		counter++;
	    		if(counter <= 29){
	    			callableSt.setBigDecimal(++setterMccParam, costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
	    			logger.debug("\n mcc param "+setterMccParam+ " Cost change amount :"+costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
	    			callableSt.setString(++setterMccParam, costChangesDVO.getM_strCostChangeCode() != null ? costChangesDVO.getM_strCostChangeCode() : "");
	    			logger.debug("\n mcc param "+setterMccParam+ " Cost change Code :"+costChangesDVO.getM_strCostChangeCode() != null ? costChangesDVO.getM_strCostChangeCode() : "");    			
	    			callableSt.setString(++setterMccParam, costChangesDVO.getM_strComment() != null ? costChangesDVO.getM_strComment() : "");
	    			logger.debug("\n mcc param "+setterMccParam+ " Comment : "+costChangesDVO.getM_strComment() != null ? costChangesDVO.getM_strComment() : "");
	
	    			callableSt.setDate(++setterDtParam, (Date) ((Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) != null ? (Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) : null));
	    			logger.debug("\n mcc param "+setterMccParam+ " Actual Date : "+(Date) ((Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) != null ? (Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) : null));
	
	    			callableSt.setDate(++setterDtParam, (Date) ((Utility.convertStringToSqlDate(costChangesDVO.getM_strNewQuoteDate(), "MM/dd/yyyy")) != null ? (Utility.convertStringToSqlDate(costChangesDVO.getM_strNewQuoteDate(), "MM/dd/yyyy")) : null));
	    			logger.debug("\n mcc param "+setterMccParam+ " New Date : "+(Date) ((Utility.convertStringToSqlDate(costChangesDVO.getM_strNewQuoteDate(), "MM/dd/yyyy")) != null ? (Utility.convertStringToSqlDate(costChangesDVO.getM_strNewQuoteDate(), "MM/dd/yyyy")) : null));
	    		}else
	    			break;
    	}
        
        for (int i = counter; i < 29; i++) {
        	callableSt.setBigDecimal(++setterMccParam, new BigDecimal(0.0000));
			callableSt.setString(++setterMccParam, "");
			callableSt.setString(++setterMccParam, "");
        	callableSt.setDate(++setterDtParam, (Date)null);
        	callableSt.setDate(++setterDtParam, (Date)null);
			
		}
        
        callableSt.setBigDecimal(184, inDVO.getM_strPartQuoteProcess() != null ? new BigDecimal(inDVO.getM_strPartQuoteProcess()) : new BigDecimal(0));//184
        logger.debug("\n Part Quote process : "+inDVO.getM_strPartQuoteProcess() != null ? inDVO.getM_strPartQuoteProcess() : "");
		callableSt.setString(185, inDVO.getM_strPmtCurrency() != null ? inDVO.getM_strPmtCurrency() : "");//185
        callableSt.setString(186, "FCEPCD2");//186
        //callableSt.setString(100, "mmt0323");//187
        callableSt.setString(187, requestDVO.getM_userInfoDVO().getM_strUserLogonId());
        
        callableSt.setBigDecimal(304, inDVO.getM_strProcessBaseCostInYen() != null ? new BigDecimal(inDVO.getM_strProcessBaseCostInYen()) : new BigDecimal(0));
        logger.debug("Base cost in YEN : "+inDVO.getM_strProcessBaseCostInYen());
        nbAdjAmt = new BigDecimal(Utility.isStringNullOrEmpty(inDVO.getM_strAdjAmtReviewInYen()) ? "0" : inDVO.getM_strAdjAmtReviewInYen());
        logger.debug("Adjstment Amount : "+nbAdjAmt);
        callableSt.setBigDecimal(305, nbAdjAmt != null ? nbAdjAmt : new BigDecimal(0));
        callableSt.setBigDecimal(306, inDVO.getM_strPartQuoteProcessInYen() != null ? new BigDecimal(inDVO.getM_strPartQuoteProcessInYen()) : new BigDecimal(0));
        logger.debug("\n Part Quote process in YEN: "+inDVO.getM_strPartQuoteProcessInYen() != null ? inDVO.getM_strPartQuoteProcessInYen() : "");
        callableSt.setString(336, inDVO.getM_strProcBaseCostComments() != null ? inDVO.getM_strProcBaseCostComments().toUpperCase() : "");
        callableSt.registerOutParameter(337, Types.VARCHAR);
        callableSt.registerOutParameter(338, Types.VARCHAR);
        
        m_strMPCE_status = callableSt.executeUpdate();
        String returnCode = callableSt.getString(337);
        String returnMessage = callableSt.getString(338);
        if(null != returnCode && returnCode.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUCCESS_RETURN_CODE)
        		&& (null == returnMessage || returnMessage.trim().isEmpty())){
        	isSuccess = true;
        } else {
        	isSuccess = false;
        }
       logger.debug("\n Status value : "+ m_strMPCE_status);
    }catch(Exception e){
    	throwDatabaseException(e);
    }
    finally {
    	cleanUp(connection, callableSt, null, location);
    }
	logger.debug("\n Exiting updateReviewCostChangeMPCEData() .. status value >> " +m_strMPCE_status);
	return isSuccess;
}

/**
 * This method will update the 'Code' if changed in EPC1 table for MCC's. 
 */
	private void updateMCCCodeIfChanged(EventPartCostDVO inDVO,List<ReviewEventCostChangesDVO> m_lReviewEventCostChgList,String userId) throws ApplicationException{
		logger.debug("\n Entering updateMCCCodeIfChanged()");
		int status=0;
		for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
			if(costChangesDVO.getM_strOrigCostChangeCode()!=null && !costChangesDVO.getM_strOrigCostChangeCode().trim().isEmpty() 
					&& !costChangesDVO.getM_strOrigCostChangeCode().equalsIgnoreCase(costChangesDVO.getM_strCostChangeCode())){
				status = getJdbcTemplateObject().update(replaceSchemaNames(UPDATE_MCC_CODE_IF_CHANGED) 
						, new Object[]{userId, costChangesDVO.getM_strCostChangeCode(), "FCEPCD2"
						,inDVO.getM_strEventName(), inDVO.getM_bigEventRev(), inDVO.getM_strPartNo() 
					, inDVO.getM_strPartColor(), inDVO.getM_nSupplierNumber(), inDVO.getM_strPlantLoc()
					,costChangesDVO.getM_strOrigCostChangeCode(),(Date) ((Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) != null ? (Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) : null)});
			}
    	}
		logger.debug("\n Exiting updateMCCCodeIfChanged()");
	}

public boolean updateReviewCostChangeBUCEData(RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering updateReviewCostChangeBUCEData()");
	int m_strBUCE_status=0;
	boolean status= false;
	HashMap hmpReviewCostMap = new HashMap();
    HashMapDVO hmpMapDVO = (HashMapDVO)requestDVO.getM_abstractDVO();
    hmpReviewCostMap  = hmpMapDVO.getM_hmpMap();
	EventPartCostDVO inDVO = new EventPartCostDVO();
	Map<String,EventProdVolDVO> hmpSelectedAssetDetails = new HashMap<String, EventProdVolDVO>();
	inDVO = (EventPartCostDVO)hmpReviewCostMap.get(ApplicationConstantsIF.HMAP_KEY.SELECTED_EVENT_PART_COST_DVO);
	
	try{
		m_strBUCE_status = getJdbcTemplateObject().update(replaceSchemaNames(UPDATE_REVIEW_COST_CHANGE_BUCE) 
				, new Object[]{inDVO.getM_strBaseCost(), inDVO.getM_strPmtCurrency(), "FCEPCD3", requestDVO.getM_userInfoDVO().getM_strUserLogonId()
			, inDVO.getM_strEventName(), inDVO.getM_bigEventRev(), inDVO.getM_strPartNo() 
			, inDVO.getM_strPartColor(), inDVO.getM_nSupplierNumber(), inDVO.getM_strPlantLoc()});
		
		logger.debug("\n Exiting updateReviewCostChangeBUCEData() .. status value >> " +m_strBUCE_status);
		if(m_strBUCE_status > 0){
			status = true;
		}
			
	}catch (Exception exception) {
		throwDatabaseException(exception);
	}
	return status;
}


 //TODO: later- Need to map the parameters

public int updateEventPartCostBUCEData(RequestDVO requestDVO)throws ApplicationException{
	logger.debug("\n Entering updateEventPartCostBUCEData()");
	int m_strBUCE_status=0;
	
	HashMap hmpEventPartCostMap = new HashMap();
    HashMapDVO hmpMapDVO = (HashMapDVO)requestDVO.getM_abstractDVO();
    hmpEventPartCostMap  = hmpMapDVO.getM_hmpMap();
	EventPartCostDVO inDVO = new EventPartCostDVO();
	Map<String,EventPartCostDVO> hmpSelectedEventPartCostDetails = new HashMap<String, EventPartCostDVO>(); 
    hmpSelectedEventPartCostDetails = (HashMap<String, EventPartCostDVO>)hmpEventPartCostMap.get(ApplicationConstantsIF.HMAP_KEY.EVENT_PART_COST_DETAILS);
    
    Iterator detailsMap = hmpSelectedEventPartCostDetails.entrySet().iterator();
    while (detailsMap.hasNext()) {
        Map.Entry pair = (Map.Entry)detailsMap.next();
        EventPartCostDVO  partCost = (EventPartCostDVO)pair.getValue();
        m_strBUCE_status = getJdbcTemplateObject().update(replaceSchemaNames(UPDATE_EVENT_PART_COST_LIST) 
				, new Object[]{partCost.getM_strBaseCost(), requestDVO.getM_userInfoDVO().getM_strUserLogonId(), "FCEPCS1" 
			, partCost.getM_strEventName(), partCost.getM_bigEventRev() , partCost.getM_strPartNo().trim() 
			, partCost.getM_strPartColor(), partCost.getM_nSupplierNumber(), partCost.getM_strPlantLoc()});
    }    
    	
	return m_strBUCE_status;
}
 //TODO: Later - No test data available


/*
 * This method Finds Event Part Cost based on the input provided
 * Returns List of DVO
 * Stored Proc getting called is 
 * CALL FCS615P
   (|PH_COST_EVENT_NAME|
   ,|EVENT_REV_NO|
   ,|PART_NO|
   ,|PART_COLOR_CODE|
   ,|PLANT_LOC_CODE|
   ,|SUPPLIER_NO|
   ,|RPT_CURRENCY_CODE|
   ,|ISO_CURRENCY_CODE|
   ,|PROC_SECT_CODE|
   ,|PART_SECTION_CODE|
   ,|COST_CHG_CAT_CODE|
   ,|OPERATOR|
   ,|COST_CHANGE_AMT|
   ,|MAINT_LOGON_ID_NO|
   ,|SQLCODE|
   ,|PROCLOC|)
 */
public ResponseDVO searchEventPartCost_MPCE(RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering searchEventPartCost_MPCE()");
	String location = CLASS_NAME + ".searchEventPartCost_MPCE()";
    responseDVO = new ResponseDVO();
    ListDVO listDVO = new ListDVO();
    List<EventPartCostDVO> arlEventPartCostOutList = new ArrayList<EventPartCostDVO>();
    
    EventPartCostFindDVO inDVO = (EventPartCostFindDVO)requestDVO.getM_abstractDVO();
    String str_ItemCode = inDVO.getM_strCmsItemCode();
    String str_EventName = inDVO.getM_strEventName();
    BigDecimal big_EventRev = inDVO.getM_bigEventRev();
    String str_PartNumber = inDVO.getM_strPartNo();
    String str_PartColor = inDVO.getM_strPartColor();
    String str_HamPlant = inDVO.getM_strPlantLoc();
    String str_SupplierNo = inDVO.getM_SupplierNumber();
    String str_PaymentCurrRpt = inDVO.getM_strPaymentCurrency(); //rpt currency
    String str_PaymentCurrIso = inDVO.getM_strPaymentCurrency(); //isocurrency
    String str_CostCat = inDVO.getM_strCostCategory();
    
    //below are not in use in the Stored Procedure, but kept in-case of future requirement.
    String str_EventDesc = inDVO.getM_strEventDesc();
    String str_DesignSect = inDVO.getM_strDesignSect();
    String str_CarryExclusive = inDVO.getM_strCarryExclusive();
   
    final String procedureCall = replaceSchemaNames("{call --PROC_SCHEMA--.FCS615P(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}");
    
    
    Connection connection = null;
    CallableStatement callableSt = null;
    ResultSet rs = null; 
    	
    try {
   //Get Connection instance from dataSource
    connection = getJdbcTemplateObject().getDataSource().getConnection();
    callableSt = connection.prepareCall(procedureCall);
    
    callableSt.setString(1, str_EventName);
    callableSt.setBigDecimal(2, big_EventRev);
    callableSt.setString(3, str_PartNumber);
    callableSt.setString(4, str_PartColor);
    callableSt.setString(5, str_HamPlant);
    callableSt.setString(6, str_SupplierNo);
    callableSt.setString(7, str_PaymentCurrRpt); //Rpt
    callableSt.setString(8, str_PaymentCurrIso); //Iso
    
    
    callableSt.setString(9, inDVO.getM_strProcGroup()!= null ? inDVO.getM_strProcGroup() : "");
    callableSt.setString(10, "");
    callableSt.setString(11, ""); //Cost cat code - str_CostCat
    callableSt.setString(12, "");
    callableSt.setString(13, "123415.112"); // similar values set in VB

    callableSt.setString(14, inDVO.getM_strPartLevel());
    callableSt.setString(15, inDVO.getM_bSupply());
    callableSt.setString(16, requestDVO.getM_userInfoDVO().getM_strUserLogonId()); // similar values set in VB
    callableSt.registerOutParameter(17, Types.VARCHAR); 
    callableSt.registerOutParameter(18, Types.VARCHAR);
    logger.debug("\n  searchEventPartCost_MPCE() - Before calling FCS615P");
    //Call Stored Procedure
    rs = callableSt.executeQuery();
    String partLevel = "";
    logger.debug("\n  searchEventPartCost_MPCE() - After calling FCS615P");
    if(rs != null){
    	int rowKeyid = 0;
    	while(rs.next()){
        	EventPartCostDVO eventCostDVO =  new EventPartCostDVO();
        	eventCostDVO.setM_strPartNo(rs.getString(1));
        	eventCostDVO.setM_strPartColor(rs.getString(2));
        	eventCostDVO.setM_partName(rs.getString(3));
        	eventCostDVO.setM_strPlantLoc(rs.getString(4));
        	eventCostDVO.setM_nSupplierNumber(rs.getString(5));
        	eventCostDVO.setM_strSupplierName(rs.getString(6));
        	eventCostDVO.setM_strProcGroup(rs.getString(7));
        	eventCostDVO.setM_strCarryExclusive(rs.getString(8));
        	eventCostDVO.setM_strRptCurr(rs.getString(9));
        	eventCostDVO.setM_strBaseCost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(10)));
        	eventCostDVO.setM_strCurrMnthCstChng(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(11)));
        	eventCostDVO.setM_strNewCost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(12)));
        	eventCostDVO.setM_strPartQuoteProcess(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(13)));// check in table
        	eventCostDVO.setM_strTBACost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(14))); // check in table
        	
        	eventCostDVO.setM_strPurchaseBaseCost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(15)));
        	eventCostDVO.setM_strCurrMnthPurCostChng(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(16)));
        	eventCostDVO.setM_strPurchaseEndCost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(17)));
        	eventCostDVO.setM_strPartQuotePurchase(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(18)));
        	eventCostDVO.setM_strPurchaseTba(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(19)));
        	eventCostDVO.setM_strProcBaseCostComments(rs.getString(33)!=null?rs.getString(33).trim():"");
        	
        	partLevel = rs.getString(31)!=null ? rs.getString(31).trim() : "";
        	if("AL".equals(partLevel))
        		eventCostDVO.setM_strPartLevel("L1/Supply");
        	else if("L1".equals(partLevel))
        		eventCostDVO.setM_strPartLevel("L1");
        	else if("Y".equals(partLevel))
        		eventCostDVO.setM_strPartLevel("Supply");
        	
        	eventCostDVO.setM_strSupply(rs.getString(32));
        	

        	
        	
        	eventCostDVO.setM_bSp506(false);
        	eventCostDVO.setM_bSp615(true);
        	
        	eventCostDVO.setM_strItemEventCode(str_ItemCode);
        	eventCostDVO.setM_strEventName(str_EventName);
        	eventCostDVO.setM_bigEventRev(big_EventRev);
        	
        	       	        	
        	eventCostDVO.setM_nEventPartCostRowKey(rowKeyid++);
        	
        	arlEventPartCostOutList.add(eventCostDVO);
    	}
    	
    }

   }catch (SQLException e) {
	   throwDatabaseException(e);
   } finally {
	  cleanUp(connection, callableSt, rs, location);
   }
 
    listDVO.setList(arlEventPartCostOutList);
     responseDVO.setM_abstractDVO(listDVO);
    
     logger.debug("\n Exiting "+location+" location ");
    return responseDVO;
	
  }

/*
 * This method Finds Event Part Cost based on the input provided
 * Returns List of DVO
 *Stored Proc getting called is 
 *   * Calling DB2 Stored Procedure
     * Pass jdbcTemlate and name of the stored Procedure.
     * CALL FCS506P
     * (|PH_COST_EVENT_NAME|returns the ResponseDVO to service
     * ,|EVENT_REV_NO|
     * ,|PART_NO|
     * ,|PART_COLOR_CODE|
     * ,|SUPPLIER_NO|
     * ,|PART_STAGE_CODE|
     * ,|PROC_SECT_CODE|
     * ,|RPT_CURRENCY_CODE|
     * ,|ISO_CURRENCY_CODE|
     * ,|PLANT_LOC_CODE|
     * ,|PART_SECTION_CODE|
     * ,|IMPACT_MONTHS|
     * ,|DATA_MAINT_PROG_NO|
     * ,|MAINT_LOGON_ID_NO|
     * ,|SQLCODE|
     * ,|ERROR_MSG|)
     *
 */
public ResponseDVO searchEventPartCost_BUCE(RequestDVO requestDVO) throws ApplicationException{
	//got EventPartCostFindDVO
	logger.debug("\n Entering searchEventPartCost_BUCE ");
	String location = CLASS_NAME + ".searchEventPartCost_BUCE";
    responseDVO = new ResponseDVO();
    ListDVO listDVO = new ListDVO();
    List<EventPartCostDVO> arlEventPartCostOutList = new ArrayList<EventPartCostDVO>();
    
    EventPartCostFindDVO inDVO = (EventPartCostFindDVO)requestDVO.getM_abstractDVO();
    String str_ItemCode = inDVO.getM_strCmsItemCode();
    String str_EventName = inDVO.getM_strEventName();
    BigDecimal big_EventRev = inDVO.getM_bigEventRev();
    String str_PartNumber = inDVO.getM_strPartNo();
    String str_PartColor = inDVO.getM_strPartColor();
    String str_SupplierNo = inDVO.getM_SupplierNumber();
    String str_PartStage  = inDVO.getM_strPartStageCode();
    String str_ProcGrp = inDVO.getM_strProcGroup(); //proc sect
    String str_PaymentCurrRpt = inDVO.getM_strPaymentCurrency(); //rpt currency
    String str_PaymentCurrIso = inDVO.getM_strPaymentCurrency(); //isocurrency
    String str_HamPlant = inDVO.getM_strPlantLoc();
    String str_PartSect = inDVO.getM_strDesignSect();
    String str_ImpMnths = "15";
    String str_DataMaintProg = "FCEPCS1";
    String str_MainLogonId = requestDVO.getM_userInfoDVO().getM_strUserLogonId();
    String str_SpName = "FCS506P";
    
    //below are not in use in the Stored Procedure
    String str_EventDesc = inDVO.getM_strEventDesc();
    String str_DesignSect = inDVO.getM_strDesignSect();
    String str_CarryExclusive = inDVO.getM_strCarryExclusive();
    String str_CostCat = inDVO.getM_strCostCategory();
        
    //code starts For Connection object
    
    final String procedureCall = replaceSchemaNames("{call --PROC_SCHEMA--.FCS506P(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}");
    Connection connection = null;
    CallableStatement callableSt = null;
    ResultSet rs = null;
    try {
   //Get Connection instance from dataSource
    connection = getJdbcTemplateObject().getDataSource().getConnection();
    callableSt = connection.prepareCall(procedureCall);
    
    callableSt.setString(1, str_EventName);
    callableSt.setBigDecimal(2, big_EventRev);
    callableSt.setString(3, str_PartNumber);
    callableSt.setString(4, str_PartColor);
    callableSt.setString(5, str_SupplierNo);
    callableSt.setString(6, str_CarryExclusive);
    callableSt.setString(7, str_ProcGrp);
    callableSt.setString(8, str_PaymentCurrRpt); //Rpt
    callableSt.setString(9, str_PaymentCurrIso); //Iso
    callableSt.setString(10, str_HamPlant);
    callableSt.setString(11, str_PartSect);
    callableSt.setString(12, str_ImpMnths);
    callableSt.setString(13, str_DataMaintProg);
    callableSt.setString(14, str_MainLogonId);
    callableSt.registerOutParameter(15, Types.VARCHAR);
    callableSt.registerOutParameter(16, Types.VARCHAR);
    logger.debug("\n  searchEventPartCost_BUCE() - Before calling FCS506P");
    //Call Stored Procedure
    rs = callableSt.executeQuery();
    logger.debug("\n  searchEventPartCost_BUCE() - After calling FCS615P");
    
    if(rs != null){
    	int rowKeyid = 0;
    	while(rs.next()){
        	EventPartCostDVO eventCostDVO =  new EventPartCostDVO();
        	eventCostDVO.setM_strPartNo(rs.getString(3));
        	eventCostDVO.setM_strPartColor(rs.getString(4));
        	eventCostDVO.setM_partName(rs.getString(10));
        	eventCostDVO.setM_strPlantLoc(rs.getString(6));
        	eventCostDVO.setM_nSupplierNumber(rs.getString(5));
        	eventCostDVO.setM_strSupplierName(rs.getString(11));
        	eventCostDVO.setM_strProcGroup(rs.getString(8));
        	eventCostDVO.setM_strPartStage(rs.getString(7));
        	eventCostDVO.setM_strRptCurr(rs.getString(9));
        	eventCostDVO.setM_strBaseCost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(12)));
        	eventCostDVO.setM_bSp506(true);
        	eventCostDVO.setM_bSp615(false);

        	eventCostDVO.setM_strItemEventCode(str_ItemCode);
        	eventCostDVO.setM_strItemEventCode(str_ItemCode);
        	eventCostDVO.setM_strEventName(str_EventName);
        	eventCostDVO.setM_bigEventRev(big_EventRev);
        	
        	eventCostDVO.setM_nEventPartCostRowKey(rowKeyid++);
        	arlEventPartCostOutList.add(eventCostDVO);
    	}
    	
    }

   }catch (SQLException e) {

   e.printStackTrace();

   } finally {
	   cleanUp(connection, callableSt, rs, location);
   }
    
 
//Test code ends
    listDVO.setList(arlEventPartCostOutList);
     responseDVO.setM_abstractDVO(listDVO);
    
     logger.debug("\n Exiting "+location+" location ");
    return responseDVO;
	
}


public ResponseDVO getCostChangesGrid(RequestDVO requestDVO) throws ApplicationException{
	
	String location = CLASS_NAME + ".getCostChangesGrid";
	logger.debug("\n Entering getCostChangesGrid "+location);
	
	ResponseDVO responseDVO = new ResponseDVO();
	List<ReviewEventCostChangesDVO> reviewEventCostChangesListDVO = new ArrayList<ReviewEventCostChangesDVO>();
	EventPartCostDVO inDVO = (EventPartCostDVO)requestDVO.getM_abstractDVO();
	int n_rowKeyIdReview=0;
	String sqlQuery = PROCESS_COST_CHANGES_GRID;
	BigDecimal exRate = new BigDecimal(1);
	BigDecimal fobRate = new BigDecimal(1);
	
	List<Map<String,Object>> results = null; 
	java.util.Date utilDate = null;
	String pmtCurrency = "";

	exRate = inDVO.getM_bigExRate();
	fobRate = inDVO.getM_bigFobRate();
	BigDecimal costInUsd = new BigDecimal(0.0000);
	BigDecimal costInYen = new BigDecimal(0.0000);
	
	results = getJdbcTemplateObject().queryForList(sqlQuery, new Object[] {inDVO.getM_strEventName(),inDVO.getM_bigEventRev(),inDVO.getM_strPartNo(),inDVO.getM_strPartColor(),inDVO.getM_strPlantLoc(),inDVO.getM_nSupplierNumber()});
	if(results != null){
		
		for(Map map: results){
			ReviewEventCostChangesDVO reviewEventCostChangesDVO = new ReviewEventCostChangesDVO();
			String code = Utility.trimStringValue(((String)map.get("COST_CHANGE_CODE")));
			String codeReason = Utility.trimStringValue(((String)map.get("CODE_DESC_TEXT")));
			reviewEventCostChangesDVO.setM_strCostChangeCode(code);
			reviewEventCostChangesDVO.setM_strOrigCostChangeCode(code);
			reviewEventCostChangesDVO.setM_strCodeDesc(codeReason);
			reviewEventCostChangesDVO.setM_strComment(((String)map.get("COMMENT_TEXT")));
			
			pmtCurrency = Utility.trimStringValue((String)map.get("ISO_CURRENCY_CODE"));
			if("USD".equalsIgnoreCase(pmtCurrency)){
				if(!Utility.isStringNullOrEmpty(inDVO.getM_strItemEventCode())&&inDVO.getM_strItemEventCode().equalsIgnoreCase("E2CE")){
					reviewEventCostChangesDVO.setM_bigCostChangeAmt(map.get("COST_CHANGE_AMT")!=null ? ((BigDecimal)map.get("COST_CHANGE_AMT")).setScale(4, RoundingMode.HALF_UP) : new BigDecimal(0.0000));
					reviewEventCostChangesDVO.setM_bigCostChangeAmtInYen(map.get("COST_CHANGE_AMT_JPY")!=null ? ((BigDecimal)map.get("COST_CHANGE_AMT_JPY")).setScale(4, RoundingMode.HALF_UP) : new BigDecimal(0.0000));
				}else{
					if(!Utility.isStringNullOrEmpty(inDVO.getM_nSupplierNumber())&&inDVO.getM_nSupplierNumber().contains("JN")){
						reviewEventCostChangesDVO.setM_bigCostChangeAmt(map.get("COST_CHANGE_AMT_JPY")!=null ? ((BigDecimal)map.get("COST_CHANGE_AMT_JPY")).setScale(4, RoundingMode.HALF_UP) : new BigDecimal(0.0000));
					}else{
						reviewEventCostChangesDVO.setM_bigCostChangeAmt(map.get("COST_CHANGE_AMT")!=null ? ((BigDecimal)map.get("COST_CHANGE_AMT")).setScale(4, RoundingMode.HALF_UP) : new BigDecimal(0.0000));
					}
					reviewEventCostChangesDVO.setM_bigCostChangeAmtInYen(map.get("COST_CHANGE_AMT_JPY")!=null ? ((BigDecimal)map.get("COST_CHANGE_AMT_JPY")).setScale(4, RoundingMode.HALF_UP) : new BigDecimal(0.0000));
				}
			}
			else if("JPY".equalsIgnoreCase(pmtCurrency)){
				costInYen = ((BigDecimal)map.get("COST_CHANGE_AMT"));
				reviewEventCostChangesDVO.setM_bigCostChangeAmtInYen(costInYen);
				
				if(exRate!=null && exRate.compareTo(new BigDecimal(0))!=0){
					costInUsd = exRate!=null && fobRate!=null && costInYen!=null ? costInYen.multiply(fobRate).divide(exRate, 4, RoundingMode.HALF_UP) : new BigDecimal(0);
				}
				if(inDVO.getM_nSupplierNumber().contains("JN"))
					reviewEventCostChangesDVO.setM_bigCostChangeAmt(costInYen);
				else
					reviewEventCostChangesDVO.setM_bigCostChangeAmt(costInUsd);
			}
			
			utilDate = map.get("NEW_QUOTE_EFF_DATE") != null ? Utility.convertSqlDateToUtilDate((java.sql.Date)map.get("NEW_QUOTE_EFF_DATE")):null;
			reviewEventCostChangesDVO.setM_strNewQuoteDate(utilDate != null ? (Utility.convertFromUtilDateToStr(utilDate, "MM/dd/yyyy")):null );
			reviewEventCostChangesDVO.setM_strActQuoteDate(utilDate != null ? (Utility.convertFromUtilDateToStr(utilDate, "MM/dd/yyyy")):null );
			
			reviewEventCostChangesDVO.setN_rowKeyIdRev(n_rowKeyIdReview++);
			reviewEventCostChangesDVO.setM_bIsAmtEditable(true);
			reviewEventCostChangesDVO.setM_bIsProcCodeEditable(true);
			reviewEventCostChangesDVO.setM_bIsProcReasonEditable(true);
			reviewEventCostChangesDVO.setM_bIsProcEffDateEditable(true);
			reviewEventCostChangesDVO.setM_bIsProcCommentsEditable(true);
			reviewEventCostChangesDVO.setM_strNewCostChngEntry("");
			reviewEventCostChangesDVO.setM_bShowComments(true);
			reviewEventCostChangesListDVO.add(reviewEventCostChangesDVO);
		}
	}
	ListDVO listDVO = new ListDVO();
	listDVO.setList(reviewEventCostChangesListDVO);
	
	responseDVO.setM_abstractDVO(listDVO);
	logger.debug("\n Exiting getCostChangesGrid "+location);
	return responseDVO;
}

public ResponseDVO getPurchaseCostChangesGrid(RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering getCostChangesGrid ");
	String location = CLASS_NAME + ".getCostChangesGrid";
	ResponseDVO responseDVO = new ResponseDVO();
	List<ReviewEventCostChangesDVO> reviewEventCostChangesListDVO = new ArrayList<ReviewEventCostChangesDVO>();
	EventPartCostDVO inDVO = (EventPartCostDVO)requestDVO.getM_abstractDVO();
	int n_rowKeyIdReview=0;
	BigDecimal exRate = inDVO.getM_bigExRate();
	BigDecimal fobRate = inDVO.getM_bigFobRate();
	BigDecimal costInUsd = new BigDecimal(0.0000);
	BigDecimal costInYen = new BigDecimal(0.0000);
	String pmtCurrency = "";
	
	List<Map<String,Object>> results = null;
	results = getJdbcTemplateObject().queryForList(PURCHASE_COST_CHANGES_GRID, new Object[] {inDVO.getM_strEventName(),inDVO.getM_bigEventRev(),inDVO.getM_strPartNo(),inDVO.getM_strPartColor(),inDVO.getM_strPlantLoc(),inDVO.getM_nSupplierNumber()});
	if(results != null){
		
		for(Map map: results){
			ReviewEventCostChangesDVO reviewEventCostChangesDVO = new ReviewEventCostChangesDVO();
			String code = Utility.trimStringValue(((String)map.get("COST_CHANGE_CODE")));
			String codeReason = Utility.trimStringValue(((String)map.get("CODE_DESC_TEXT")));
			reviewEventCostChangesDVO.setM_strCostChangeCode(code);
			reviewEventCostChangesDVO.setM_strCodeDesc(codeReason);
			reviewEventCostChangesDVO.setM_strNewQuoteDate(map.get("NEW_QUOTE_EFF_DATE") != null ? (Utility.convertFromUtilDateToStr(Utility.convertSqlDateToUtilDate((java.sql.Date)map.get("NEW_QUOTE_EFF_DATE")), "MM/dd/yyyy")):null );
			reviewEventCostChangesDVO.setM_strComment(((String)map.get("COMMENT_TEXT")));
			reviewEventCostChangesDVO.setM_strActQuoteDate(map.get("NEW_QUOTE_EFF_DATE") != null ? (Utility.convertFromUtilDateToStr(Utility.convertSqlDateToUtilDate((java.sql.Date)map.get("NEW_QUOTE_EFF_DATE")), "MM/dd/yyyy")):null );
			
			pmtCurrency = Utility.trimStringValue((String)map.get("ISO_CURRENCY_CODE"));
			if("USD".equalsIgnoreCase(pmtCurrency)){
				reviewEventCostChangesDVO.setM_bigCostChangeAmt(map.get("COST_CHANGE_AMT")!=null ? ((BigDecimal)map.get("COST_CHANGE_AMT")).setScale(4, RoundingMode.HALF_UP) : new BigDecimal(0.0000));
				reviewEventCostChangesDVO.setM_bigCostChangeAmtInYen(map.get("COST_CHANGE_AMT_JPY")!=null ? ((BigDecimal)map.get("COST_CHANGE_AMT_JPY")).setScale(5, RoundingMode.HALF_UP) : new BigDecimal(0.0000));
			}
			else if("JPY".equalsIgnoreCase(pmtCurrency)){
				costInYen = ((BigDecimal)map.get("COST_CHANGE_AMT"));
				reviewEventCostChangesDVO.setM_bigCostChangeAmtInYen(costInYen);
				
				if(exRate.compareTo(new BigDecimal(0))!=0){
					costInUsd = exRate!=null && fobRate!=null && costInYen!=null ? costInYen.multiply(fobRate).divide(exRate, 4, RoundingMode.HALF_UP) : new BigDecimal(0);
				}
				reviewEventCostChangesDVO.setM_bigCostChangeAmt(costInUsd);
			}
			
			reviewEventCostChangesDVO.setN_rowKeyIdRev(n_rowKeyIdReview++);
			reviewEventCostChangesDVO.setM_bIsAmtEditable(false);
			reviewEventCostChangesDVO.setM_bIsPurCodeEditable(false);
			reviewEventCostChangesDVO.setM_bIsPurReasonEditable(false);
			reviewEventCostChangesDVO.setM_bIsPurEffDateEditable(false);
			reviewEventCostChangesDVO.setM_bIsPurCommentsEditable(false);
			reviewEventCostChangesDVO.setM_strNewCostChngEntry("");
			reviewEventCostChangesDVO.setM_bShowComments(true);
			reviewEventCostChangesListDVO.add(reviewEventCostChangesDVO);
		}
	}
	ListDVO listDVO = new ListDVO();
	listDVO.setList(reviewEventCostChangesListDVO);
	
	responseDVO.setM_abstractDVO(listDVO);
	return responseDVO;
}

public ResponseDVO searchFocusCodes(RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering searchFocusCodes ");
	ResponseDVO responseDVO = new ResponseDVO();
	ListDVO listDVO = new ListDVO();
    List<FocusCodesDVO> arlFocusCodesOutList = new ArrayList<FocusCodesDVO>();
    int n_rowKeyId=0;
    List<Map<String,Object>> results = null;
    FocusCodesFindDVO focusCodeFindinDVO = (FocusCodesFindDVO)requestDVO.getM_abstractDVO();
    String codeNm = (focusCodeFindinDVO.getM_strCodeName()).trim();
    String code = (focusCodeFindinDVO.getM_strCode()).trim();
    String tableName="";
    if(codeNm!=null && !codeNm.trim().isEmpty() && 
    		(codeNm.trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.ESSBASE_MAP_WEIGHT) ||
    				codeNm.trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.ESSBASE_MAP_PRICE))){
    	tableName="FCEBM1";
    }else{
    	tableName="FCCOD1";
    }
    
    //no values filled
    if(codeNm.equals("CODE_NAME") && code.equals("CODE")){
    	results = getJdbcTemplateObject().queryForList(CODES_SELECT_GRID);
    }
    //only code name selected and code is blank
    if(!(codeNm.equals("CODE_NAME")) && (code.equals("CODE"))){
    	String query = "SELECT CODE_NAME, CODE, ABBR_CDE_DESC_TEXT, CODE_DESC_TEXT FROM " + tableName +
    	" WHERE CODE_NAME='"+ codeNm +"'AND CODE="+ code;
    	results = getJdbcTemplateObject().queryForList(query);
    }
    //only code filled and codename is blank
    if(codeNm.equals("CODE_NAME") && !(code.equals("CODE"))){
    	String query = "SELECT CODE_NAME, CODE, ABBR_CDE_DESC_TEXT, CODE_DESC_TEXT FROM " + tableName +
    	" WHERE CODE_NAME="+ codeNm +" AND CODE='"+ code+"'";
    	results = getJdbcTemplateObject().queryForList(query);
    }
    //both code name and code are filled
    if(!(codeNm.equals("CODE_NAME")) && !(code.equals("CODE"))){
    	String query = "SELECT CODE_NAME, CODE, ABBR_CDE_DESC_TEXT, CODE_DESC_TEXT FROM " + tableName +
    	" WHERE CODE_NAME='"+ codeNm +"'AND CODE='"+ code+"'";
    	results = getJdbcTemplateObject().queryForList(query);
    }
    
	if(results != null){
		for(Map map : results){
			FocusCodesDVO focCodesDVO = new FocusCodesDVO();
			focCodesDVO.setM_strCodeName(Utility.trimStringValue(((String)map.get("CODE_NAME"))));
			focCodesDVO.setM_strCode(Utility.trimStringValue(((String)map.get("CODE"))));
			focCodesDVO.setM_strAbbrDesc(Utility.trimStringValue(((String)map.get("ABBR_CDE_DESC_TEXT"))));
			focCodesDVO.setM_strDesc(Utility.trimStringValue(((String)map.get("CODE_DESC_TEXT"))));
			focCodesDVO.setN_rowKeyFocusCodes(n_rowKeyId++);
			
			arlFocusCodesOutList.add(focCodesDVO);
		}
	}
	listDVO.setList(arlFocusCodesOutList);
	
	responseDVO.setM_abstractDVO(listDVO);
    logger.debug("\n Exiting searchFocusCodes ");
	return responseDVO;
}

public ResponseDVO searchCstGrp(RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Exiting searchCstGrp ");
	ResponseDVO responseDVO = new ResponseDVO();
	ListDVO listDVO = new ListDVO();
    List<FocusCodesCostGrpDVO> arlCstGrpOutList = new ArrayList<FocusCodesCostGrpDVO>();
    int n_rowKeyId=0;
    List<Map<String,Object>> results = null;
    FocusCodesCostGrpDVO cstGrpFindinDVO = (FocusCodesCostGrpDVO)requestDVO.getM_abstractDVO();
	String m_strGrpCode = cstGrpFindinDVO.getM_strCstFnGrpCode();
	String m_strPrCstChg = cstGrpFindinDVO.getM_strPrCstChgCode();
	String m_strCstChg = cstGrpFindinDVO.getM_strCstChgCode();
	
	if(m_strGrpCode.equals("COST_FUNC_GRP_CODE") && m_strPrCstChg.equals("PRI_COST_CHG_CODE") && m_strCstChg.equals("COST_CHANGE_CODE")){
		results = getJdbcTemplateObject().queryForList(GROUP_CODES_FIND);
	}
	if(!(m_strGrpCode.equals("COST_FUNC_GRP_CODE")) && m_strPrCstChg.equals("PRI_COST_CHG_CODE") && m_strCstChg.equals("COST_CHANGE_CODE")){
		String query = "SELECT COST_FUNC_GRP_CODE, PRI_COST_CHG_CODE, COST_CHANGE_CODE FROM FCGCG1 " +
		"WHERE COST_FUNC_GRP_CODE =  '"+m_strGrpCode+"' AND PRI_COST_CHG_CODE =  PRI_COST_CHG_CODE AND COST_CHANGE_CODE =  COST_CHANGE_CODE " +
		"ORDER BY PRI_COST_CHG_CODE, COST_CHANGE_CODE";
		results = getJdbcTemplateObject().queryForList(query);
	}
	if(m_strGrpCode.equals("COST_FUNC_GRP_CODE") && !(m_strPrCstChg.equals("PRI_COST_CHG_CODE")) && m_strCstChg.equals("COST_CHANGE_CODE")){
		String query = "SELECT COST_FUNC_GRP_CODE, PRI_COST_CHG_CODE, COST_CHANGE_CODE FROM FCGCG1 " +
		"WHERE COST_FUNC_GRP_CODE =  COST_FUNC_GRP_CODE AND PRI_COST_CHG_CODE = '"+m_strPrCstChg+"' AND COST_CHANGE_CODE =  COST_CHANGE_CODE " +
		"ORDER BY PRI_COST_CHG_CODE, COST_CHANGE_CODE";
		results = getJdbcTemplateObject().queryForList(query);
	}
	if(m_strGrpCode.equals("COST_FUNC_GRP_CODE") && m_strPrCstChg.equals("PRI_COST_CHG_CODE") && !(m_strCstChg.equals("COST_CHANGE_CODE"))){
		String query = "SELECT COST_FUNC_GRP_CODE, PRI_COST_CHG_CODE, COST_CHANGE_CODE FROM FCGCG1 " +
		"WHERE COST_FUNC_GRP_CODE =  COST_FUNC_GRP_CODE AND PRI_COST_CHG_CODE = PRI_COST_CHG_CODE AND COST_CHANGE_CODE = '"+m_strCstChg+"' ORDER " +
		"BY PRI_COST_CHG_CODE, COST_CHANGE_CODE";
		results = getJdbcTemplateObject().queryForList(query);
	}
	
	if(!(m_strGrpCode.equals("COST_FUNC_GRP_CODE")) && m_strPrCstChg.equals("PRI_COST_CHG_CODE") && !(m_strCstChg.equals("COST_CHANGE_CODE"))){
		String query = "SELECT COST_FUNC_GRP_CODE, PRI_COST_CHG_CODE, COST_CHANGE_CODE FROM FCGCG1 " +
		"WHERE COST_FUNC_GRP_CODE =  '"+m_strGrpCode+"' AND PRI_COST_CHG_CODE = PRI_COST_CHG_CODE AND COST_CHANGE_CODE = '"+m_strCstChg+"' ORDER " +
		"BY PRI_COST_CHG_CODE, COST_CHANGE_CODE";
		results = getJdbcTemplateObject().queryForList(query);
	}
	if(!(m_strGrpCode.equals("COST_FUNC_GRP_CODE")) && !(m_strPrCstChg.equals("PRI_COST_CHG_CODE")) && m_strCstChg.equals("COST_CHANGE_CODE")){
		String query = "SELECT COST_FUNC_GRP_CODE, PRI_COST_CHG_CODE, COST_CHANGE_CODE FROM FCGCG1 " +
		"WHERE COST_FUNC_GRP_CODE =  '"+m_strGrpCode+"' AND PRI_COST_CHG_CODE = '"+m_strPrCstChg+"' AND COST_CHANGE_CODE =  COST_CHANGE_CODE ORDER " +
		"BY PRI_COST_CHG_CODE, COST_CHANGE_CODE";
		results = getJdbcTemplateObject().queryForList(query);
	}
	if(m_strGrpCode.equals("COST_FUNC_GRP_CODE") && !(m_strPrCstChg.equals("PRI_COST_CHG_CODE")) && !(m_strCstChg.equals("COST_CHANGE_CODE"))){
		String query = "SELECT COST_FUNC_GRP_CODE, PRI_COST_CHG_CODE, COST_CHANGE_CODE FROM FCGCG1 " +
		"WHERE COST_FUNC_GRP_CODE =  COST_FUNC_GRP_CODE AND PRI_COST_CHG_CODE = '"+m_strPrCstChg+"' AND COST_CHANGE_CODE = '"+m_strCstChg+"' ORDER " +
		"BY PRI_COST_CHG_CODE, COST_CHANGE_CODE";
		results = getJdbcTemplateObject().queryForList(query);
	}
	if(!(m_strGrpCode.equals("COST_FUNC_GRP_CODE")) && !(m_strPrCstChg.equals("PRI_COST_CHG_CODE")) && !(m_strCstChg.equals("COST_CHANGE_CODE"))){
		String query = "SELECT COST_FUNC_GRP_CODE, PRI_COST_CHG_CODE, COST_CHANGE_CODE FROM FCGCG1 " +
		"WHERE COST_FUNC_GRP_CODE =  '"+m_strGrpCode+"' AND PRI_COST_CHG_CODE = '"+m_strPrCstChg+"' AND COST_CHANGE_CODE = '"+m_strCstChg+"' ORDER " +
		"BY PRI_COST_CHG_CODE, COST_CHANGE_CODE";
		results = getJdbcTemplateObject().queryForList(query);
	}
	
	
	if(results != null){
		for(Map map : results){
			FocusCodesCostGrpDVO fCdCstGrpDVO = new FocusCodesCostGrpDVO();
			fCdCstGrpDVO.setM_strCstFnGrpCodeDt((String)map.get("COST_FUNC_GRP_CODE"));
			fCdCstGrpDVO.setM_strPrCstChgCodeDt((String)map.get("PRI_COST_CHG_CODE"));
			fCdCstGrpDVO.setM_strCstChgCodeDt((String)map.get("COST_CHANGE_CODE"));
			fCdCstGrpDVO.setN_intRowKeyN(n_rowKeyId++);
			
			arlCstGrpOutList.add(fCdCstGrpDVO);
		}
	}
	listDVO.setList(arlCstGrpOutList);
	
	responseDVO.setM_abstractDVO(listDVO);
	logger.debug("\n Exiting searchCstGrp ");
	return responseDVO;
}

public void insertGenGrpCst(RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering insertGenGrpCst ");
	FocusCodesCostGrpDVO fcGenGrpNewAddDVO = (FocusCodesCostGrpDVO)requestDVO.getM_abstractDVO();
	String MAINT_LOGON_ID = requestDVO.getM_userInfoDVO().getM_strUserLogonId();
	try{
		int status = getJdbcTemplateObject().update(EventProcessingSQLIF.ADD_GEN_CST_GRP, new Object[]{fcGenGrpNewAddDVO.getM_strCstFnGrpCodeDt(),fcGenGrpNewAddDVO.getM_strPrCstChgCodeDt(),fcGenGrpNewAddDVO.getM_strCstChgCodeDt(),MAINT_LOGON_ID});
		logger.debug("\n Row Added/Inserted : "+status);
	}catch (Exception exception) {
		throwDatabaseException(exception);
	}
	
	logger.debug("\n Exiting insertGenGrpCst ");
}

public void insertUpdateFocusCodes(RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering insertFocusCodes ");
	String strCMSCodesFlag=null;
	String MAINT_LOGON_ID_NO = requestDVO.getM_userInfoDVO().getM_strUserLogonId();
	String DATA_MAINT_PROG_NO = "FCCODS1";
	FocusCodeNewAddDVO fcNewAddDVO = null; 
	HashMapDVO hmapDVO = new HashMapDVO();
	hmapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
	fcNewAddDVO = (FocusCodeNewAddDVO) hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.FOCUS_CODE_DVO);
	strCMSCodesFlag = (String)hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.FOCUS_CODE_FLAG);
	int status = 0;
	String MAINT_LOGON_ID = requestDVO.getM_userInfoDVO().getM_strUserLogonId();
	String tableName="";
    if(fcNewAddDVO.getM_strCodeNameNadd()!=null && !fcNewAddDVO.getM_strCodeNameNadd().trim().isEmpty() && 
    		(fcNewAddDVO.getM_strCodeNameNadd().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.ESSBASE_MAP_WEIGHT)||
    				fcNewAddDVO.getM_strCodeNameNadd().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.ESSBASE_MAP_PRICE)	)){
    	tableName="FCEBM1";
    }else{
    	tableName="FCCOD1";
    }
	try{
		if(ApplicationConstantsIF.APP_CONSTANTS.ADD_FLAG.equals(strCMSCodesFlag)){
			status = getJdbcTemplateObject().update(EventProcessingSQLIF.INSERT_FOCUS_CODE.replace("--TABLE_NAME--", tableName), new Object[]{fcNewAddDVO.getM_strCodeNameNadd(),fcNewAddDVO.getM_strCodeNadd(),fcNewAddDVO.getM_strAbbrDescNadd(),fcNewAddDVO.getM_strDescNadd(),MAINT_LOGON_ID});
		}else if(ApplicationConstantsIF.APP_CONSTANTS.UPDATE_FLAG.equals(strCMSCodesFlag)){
			int rowUpdated = getJdbcTemplateObject().update(EventProcessingSQLIF.UPDATE_CODES_GRID.replace("--TABLE_NAME--", tableName), new Object[]{fcNewAddDVO.getM_strCodeNadd(), fcNewAddDVO.getM_strAbbrDescNadd(), fcNewAddDVO.getM_strDescNadd(), MAINT_LOGON_ID_NO, DATA_MAINT_PROG_NO, fcNewAddDVO.getM_strCodeNameNadd(), fcNewAddDVO.getM_strCodeNadd()});
		}
	}catch (Exception exception) {
		throwDatabaseException(exception);
	}
	logger.debug("\n Row inserted : "+status);
	logger.debug("\n Exiting insertFocusCodes ");
}

public void deleteFocusCodes(RequestDVO requestDVO)throws ApplicationException{
	logger.debug("\n Entering deleteFocusCodes ");
	int n_rowKeyId=0;
    FocusCodesDVO focusCodeinDVO = (FocusCodesDVO)requestDVO.getM_abstractDVO();
    String codeNm = (focusCodeinDVO.getM_strCodeName()).trim();
    String code = (focusCodeinDVO.getM_strCode()).trim();
    String tableName="";
    if(codeNm!=null && !codeNm.trim().isEmpty() && 
    		(codeNm.trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.ESSBASE_MAP_WEIGHT)||
    				codeNm.trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.ESSBASE_MAP_PRICE)	)){
    	tableName="FCEBM1";
    }else{
    	tableName="FCCOD1";
    }
    int rowUpdated = getJdbcTemplateObject().update(EventProcessingSQLIF.DELETE_CODES.replace("--TABLE_NAME--", tableName),
    		new Object[]{focusCodeinDVO.getM_strCodeName(), focusCodeinDVO.getM_strCode()});
	logger.debug("\n Row updated : "+ rowUpdated);

	logger.debug("\n Exiting deleteFocusCodes ");
}

public void deleteGrpCst(RequestDVO requestDVO)throws ApplicationException{
	logger.debug("\n Entering deleteGrpCst ");
	FocusCodesCostGrpDVO foCddelDVO = (FocusCodesCostGrpDVO)requestDVO.getM_abstractDVO();
	
    int rowUpdated = getJdbcTemplateObject().update(EventProcessingSQLIF.GRP_CODES_DEL, new Object[]{foCddelDVO.getM_strCstFnGrpCodeDt(), foCddelDVO.getM_strPrCstChgCodeDt(), foCddelDVO.getM_strCstChgCodeDt()});
	logger.debug("\n Row updated : "+ rowUpdated);
	
	logger.debug("\n Exiting deleteGrpCst ");
}


public void updateFocusCodes (RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering updateFocusCodes ");
	String MAINT_LOGON_ID_NO = requestDVO.getM_userInfoDVO().getM_strUserLogonId();
	String DATA_MAINT_PROG_NO = "FCCODS1";
	HashMap hmpFocCodeMap = new HashMap();
    HashMapDVO hmpMapDVO = (HashMapDVO)requestDVO.getM_abstractDVO();
    hmpFocCodeMap  = hmpMapDVO.getM_hmpMap();
    Map<String,FocusCodesDVO> hmpSelectedFocusCodesDetails = new HashMap<String, FocusCodesDVO>();
    hmpSelectedFocusCodesDetails = (HashMap<String, FocusCodesDVO>)hmpFocCodeMap.get(ApplicationConstantsIF.HMAP_KEY.FOCUS_CODES_DETAILS);
    String tableName="";
    
    
    Iterator detailsMap = hmpSelectedFocusCodesDetails.entrySet().iterator();
    while (detailsMap.hasNext()) {
        Map.Entry pair = (Map.Entry)detailsMap.next();
        FocusCodesDVO  focusCodeinDVO = (FocusCodesDVO)pair.getValue();
        
        try{
        	if(focusCodeinDVO.getM_strCodeName()!=null && !focusCodeinDVO.getM_strCodeName().trim().isEmpty() && 
        			(focusCodeinDVO.getM_strCodeName().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.ESSBASE_MAP_WEIGHT)||
        					focusCodeinDVO.getM_strCodeName().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.ESSBASE_MAP_PRICE))){
            	tableName="FCEBM1";
            }else{
            	tableName="FCCOD1";
            }
    			int rowUpdated = getJdbcTemplateObject().update(EventProcessingSQLIF.UPDATE_CODES_GRID.replace("--TABLE_NAME--", tableName), new Object[]{focusCodeinDVO.getM_strCode(), focusCodeinDVO.getM_strAbbrDesc(), focusCodeinDVO.getM_strDesc(), MAINT_LOGON_ID_NO, DATA_MAINT_PROG_NO, focusCodeinDVO.getM_strCodeName(), focusCodeinDVO.getM_strCode()});
    			logger.debug("\n Row updated : "+ rowUpdated);
    	}catch (Exception exception) {
    		throwDatabaseException(exception);
    	}
    }//end of while
    
	logger.debug("\n Exiting updateFocusCodes ");
	
}

/*
 * Apply button clicked on Add New Focus codes page
 */
public void applyFocusCodes (RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering applyFocusCodes ");
	FocusCodeNewAddDVO focusCodeNewAddinDVO = (FocusCodeNewAddDVO)requestDVO.getM_abstractDVO();
	boolean bCMSCodesAddFlag = false;
	String MAINT_LOGON_ID_NO = requestDVO.getM_userInfoDVO().getM_strUserLogonId();
	String DATA_MAINT_PROG_NO = "FCCODS1";
	String tableName="";
    if(focusCodeNewAddinDVO.getM_strCodeNameNadd()!=null && !focusCodeNewAddinDVO.getM_strCodeNameNadd().trim().isEmpty() && 
    		(focusCodeNewAddinDVO.getM_strCodeNameNadd().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.ESSBASE_MAP_WEIGHT)||
    				focusCodeNewAddinDVO.getM_strCodeNameNadd().trim().equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.ESSBASE_MAP_PRICE))){
    	tableName="FCEBM1";
    }else{
    	tableName="FCCOD1";
    }
	
	try{
		int rowUpdated = getJdbcTemplateObject().update(bCMSCodesAddFlag?EventProcessingSQLIF.INSERT_FOCUS_CODE.replace("--TABLE_NAME--", tableName):EventProcessingSQLIF.UPDATE_CODES_GRID.replace("--TABLE_NAME--", tableName), new Object[]{focusCodeNewAddinDVO.getM_strCodeNadd(), focusCodeNewAddinDVO.getM_strAbbrDescNadd(), focusCodeNewAddinDVO.getM_strDescNadd(), MAINT_LOGON_ID_NO, DATA_MAINT_PROG_NO, focusCodeNewAddinDVO.getM_strCodeNameNadd(), focusCodeNewAddinDVO.getM_strCodeNadd()});
		logger.debug("\n Row updated : "+ rowUpdated);
	}catch (Exception exception) {
		throwDatabaseException(exception);
	}
		logger.debug("\n Exiting applyFocusCodes ");
}

public ResponseDVO getEventProdVolCostGrid(RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering getEventProdVolCostGrid ");
	/*CALL FCS803P ( |PH_COST_EVENT_NAME|,
	   |EVENT_REV_NO|,
	   |TGT_PLANT_LOC_CODE|,
	   |TGT_MODEL_DEV_CODE|,
	   |MTC_TYPE|,
	   |MTC_OPTION|,
	   |MODEL_CAT_CODE|,
	   |PROD_VOL_TYPE|,
	   |MAINT_LOGON_ID_NO|,
	   |DATA_MAINT_PROG_NO|,
	   |SQLCODE|,
	   |ERROR_MSG|
	)*/
	
	String location = CLASS_NAME + ".getCostChangesGrid";
	ResponseDVO responseDVO = new ResponseDVO();
	ListDVO listDVO = new ListDVO();
    List<EventProdVolDVO> arlEventPrdVolOutList = new ArrayList<EventProdVolDVO>();
    
    EventProdVolFindDVO inDVO = (EventProdVolFindDVO)requestDVO.getM_abstractDVO();
    String str_EventName = inDVO.getM_strEventName();
    BigDecimal big_EventRev = inDVO.getM_bigEventRev();
    String str_Plant = inDVO.getM_strPlantLoc();
    String str_Model = inDVO.getM_strModel();
    String str_Type = inDVO.getM_strType();
    String str_Option = inDVO.getM_strOption();
    String str_ModelCatCode = "";
    String str_ProdVolType = inDVO.getM_strPrdVolRadio();
    int int_ProdVolMnth = inDVO.getM_intPrdVolMnthRadio();
    String str_DataMaintProg = "FCS803P";
    String str_MainLogonId = requestDVO.getM_userInfoDVO().getM_strUserLogonId();
    
  //Test code starts For Connection object
    
    final String procedureCall = replaceSchemaNames("{call --PROC_SCHEMA--.FCS803P(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}");
    
    Connection connection = null;
    CallableStatement callableSt = null;
    ResultSet rs = null;
    try{
    	//Get Connection instance from dataSource
        connection = getJdbcTemplateObject().getDataSource().getConnection();
        callableSt = connection.prepareCall(procedureCall);
        
        callableSt.setString(1, str_EventName);
        callableSt.setBigDecimal(2, big_EventRev);
        callableSt.setString(3, str_Plant);
        callableSt.setString(4, str_Model);
        callableSt.setString(5, str_Type);
        callableSt.setString(6, str_Option);
        callableSt.setString(7, str_ModelCatCode);
        callableSt.setString(8, str_ProdVolType);
        callableSt.setString(9, str_MainLogonId);
        callableSt.setString(10, str_DataMaintProg);
        callableSt.registerOutParameter(11, Types.VARCHAR);
        callableSt.registerOutParameter(12, Types.VARCHAR);
        
        rs = callableSt.executeQuery();
        if(rs != null){
        	int rowKeyid = 0;
        	while(rs.next()){
            	EventProdVolDVO eventProdVolDVO = new EventProdVolDVO();
            	
            	if(int_ProdVolMnth == 15){
            		eventProdVolDVO.setM_strModel(rs.getString(4));
            		eventProdVolDVO.setM_strType(rs.getString(5));
	            	eventProdVolDVO.setM_strOption(rs.getString(6));
	            	eventProdVolDVO.setM_strCatCode(rs.getString(7));
	            	eventProdVolDVO.setM_bigTotal(rs.getBigDecimal(8));
            		eventProdVolDVO.setM_bigJan(rs.getBigDecimal(9));
            		eventProdVolDVO.setM_bigFeb(rs.getBigDecimal(10));
            		eventProdVolDVO.setM_bigMar(rs.getBigDecimal(11));
            		eventProdVolDVO.setM_bigApr(rs.getBigDecimal(12));
                	eventProdVolDVO.setM_bigMay(rs.getBigDecimal(13));
                	eventProdVolDVO.setM_bigJun(rs.getBigDecimal(14));
                	eventProdVolDVO.setM_bigJul(rs.getBigDecimal(15));
                	eventProdVolDVO.setM_bigAug(rs.getBigDecimal(16));
                	eventProdVolDVO.setM_bigSep(rs.getBigDecimal(17));
                	eventProdVolDVO.setM_bigOct(rs.getBigDecimal(18));
                	eventProdVolDVO.setM_bigNov(rs.getBigDecimal(19));
                	eventProdVolDVO.setM_bigDec(rs.getBigDecimal(20));
                	eventProdVolDVO.setM_bigNjan(rs.getBigDecimal(21));
                	eventProdVolDVO.setM_bigNfeb(rs.getBigDecimal(22));
                	eventProdVolDVO.setM_bigNmar(rs.getBigDecimal(23));
                	eventProdVolDVO.setM_intMnth(15);
                	eventProdVolDVO.setM_Mnth15(true);
                	eventProdVolDVO.setM_Mnth12(false);
                	eventProdVolDVO.setM_intRowKeyId(rowKeyid++);
                	
                	arlEventPrdVolOutList.add(eventProdVolDVO);
            	}
            	if(int_ProdVolMnth == 12){
            		eventProdVolDVO.setM_strModel(rs.getString(4));
                	eventProdVolDVO.setM_strType(rs.getString(5));
                	eventProdVolDVO.setM_strOption(rs.getString(6));
                	eventProdVolDVO.setM_strCatCode(rs.getString(7));
                	eventProdVolDVO.setM_bigTotal(rs.getBigDecimal(8));
                	eventProdVolDVO.setM_bigTotal(rs.getBigDecimal(8));
            		eventProdVolDVO.setM_bigApr(rs.getBigDecimal(12));
                	eventProdVolDVO.setM_bigMay(rs.getBigDecimal(13));
                	eventProdVolDVO.setM_bigJun(rs.getBigDecimal(14));
                	eventProdVolDVO.setM_bigJul(rs.getBigDecimal(15));
                	eventProdVolDVO.setM_bigAug(rs.getBigDecimal(16));
                	eventProdVolDVO.setM_bigSep(rs.getBigDecimal(17));
                	eventProdVolDVO.setM_bigOct(rs.getBigDecimal(18));
                	eventProdVolDVO.setM_bigNov(rs.getBigDecimal(19));
                	eventProdVolDVO.setM_bigDec(rs.getBigDecimal(20));
                	eventProdVolDVO.setM_bigNjan(rs.getBigDecimal(21));
                	eventProdVolDVO.setM_bigNfeb(rs.getBigDecimal(22));
                	eventProdVolDVO.setM_bigNmar(rs.getBigDecimal(23));
                	eventProdVolDVO.setM_intMnth(12);
                	eventProdVolDVO.setM_Mnth15(false);
                	eventProdVolDVO.setM_Mnth12(true);
                	eventProdVolDVO.setM_intRowKeyId(rowKeyid++);
                	
                	arlEventPrdVolOutList.add(eventProdVolDVO);
            	}
            	
            	
        	}
        }
        
    }catch(SQLException e){
    	e.printStackTrace();
    }finally {
    	cleanUp(connection, callableSt, rs, location);
    }
    
    listDVO.setList(arlEventPrdVolOutList);
	responseDVO.setM_abstractDVO(listDVO);
	
	logger.debug("\n Exiting getEventProdVolCostGrid ");
	return responseDVO;
}


/*
 * Method updates data from Event prod vol cost grid in DB
 */
public int updateEventProdVolCost(RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering updateEventProdVolCost ");
	/*CALL FCS804P (|1|,
            |2|,
            |3|,
            |4|,
            |5|,
            |6|,
            |7|,                          
            |9|,
            |10|,
            |11|,
            |12|,
            |13|,
            |14|,
            |15|,
            |16|,
            |17|,
            |18|,
            |19|,
            |20|,
            |21|,
            |22|,
            |23|,                          
|PROD_VOL_TYPE|,
            |MODEL_YEAR_DATE|, 
            |MAINT_LOGON_ID_NO|,
            |DATA_MAINT_PROG_NO|,
            |SQLCODE|,
            |ERROR_MSG|)
	*/
	/*
	PI-MONTH-PLAN-QTY-01 
    PI-MONTH-PLAN-QTY-02 
    PI-MONTH-PLAN-QTY-03 
    PI-MONTH-PLAN-QTY-04 
    PI-MONTH-PLAN-QTY-05 
    PI-MONTH-PLAN-QTY-06 
    PI-MONTH-PLAN-QTY-07 
    PI-MONTH-PLAN-QTY-08 
    PI-MONTH-PLAN-QTY-09 
    PI-MONTH-PLAN-QTY-10 
    PI-MONTH-PLAN-QTY-11 
    PI-MONTH-PLAN-QTY-12 
    PI-MONTH-PLAN-QTY-13 
    PI-MONTH-PLAN-QTY-14 
    PI-MONTH-PLAN-QTY-15 */
    
	String location = CLASS_NAME + ".updateEventProdVolCost";
	int status=-100;//Assigning default value as -100 because -1 is a status hence cannot have -1 as default value.
	ResponseDVO responseDVO = new ResponseDVO();
	ListDVO listDVO = new ListDVO();
    	
	String procedureCall = replaceSchemaNames("{call --PROC_SCHEMA--.FCS804P(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}");
    Connection connection = null;
    HashMap hmpProdVolMap = new HashMap();
    HashMapDVO hmpMapDVO = (HashMapDVO)requestDVO.getM_abstractDVO();
    hmpProdVolMap  = hmpMapDVO.getM_hmpMap();
    EventProdVolDVO eventProdVolDVO = new EventProdVolDVO();
    Map<String,EventProdVolDVO> hmpSelectedAssetDetails = new HashMap<String, EventProdVolDVO>();
    hmpSelectedAssetDetails = (HashMap<String, EventProdVolDVO>)hmpProdVolMap.get(ApplicationConstantsIF.HMAP_KEY.EVENT_PROD_VOL_DETAILS);
    eventProdVolDVO = (EventProdVolDVO)hmpProdVolMap.get(ApplicationConstantsIF.HMAP_KEY.EVENT_PROD_VOL_DVO);
    
    Iterator detailsMap = hmpSelectedAssetDetails.entrySet().iterator();
    while (detailsMap.hasNext()) {
        Map.Entry pair = (Map.Entry)detailsMap.next();
        EventProdVolDVO  inDVO= (EventProdVolDVO)pair.getValue();
        String str_EventName = eventProdVolDVO.getM_strEventName();// PI-PH-COST-EVENT-NAME
        BigDecimal big_EventRev = eventProdVolDVO.getN_bigEventRev();// PI-EVENT-REV-NO      
        String str_PlantLoc = eventProdVolDVO.getM_strPlantLoc();// PI-TGT-PLANT-LOC-CODE
        String str_Model = inDVO.getM_strModel() != null ? inDVO.getM_strModel() : ""; // 4PI-TGT-MODEL-DEV-CODE
        String str_Type = inDVO.getM_strType() != null ? inDVO.getM_strType() : ""; // PI-MTC-TYPE 
        String str_Option = inDVO.getM_strOption() != null ? inDVO.getM_strOption().trim() : ""; // PI-MTC-OPTION         
        String str_catCode = inDVO.getM_strCatCode(); //PI-MODEL-CAT-CODE 
        
        BigDecimal big_JanMnth = inDVO.getM_bigJan() == null?new BigDecimal(0): inDVO.getM_bigJan();
        BigDecimal big_FebMnth = inDVO.getM_bigFeb() == null?new BigDecimal(0): inDVO.getM_bigFeb();
        BigDecimal big_MarMnth = inDVO.getM_bigMar() == null?new BigDecimal(0): inDVO.getM_bigMar();
        BigDecimal big_AprMnth = inDVO.getM_bigApr();
        BigDecimal big_MayMnth = inDVO.getM_bigMay();
        BigDecimal big_JunMnth = inDVO.getM_bigJun();
        BigDecimal big_JulMnth = inDVO.getM_bigJul();
        BigDecimal big_AugMnth = inDVO.getM_bigAug();
        BigDecimal big_SepMnth = inDVO.getM_bigSep();
        BigDecimal big_OctMnth = inDVO.getM_bigOct();
        BigDecimal big_NovMnth = inDVO.getM_bigNov();
        BigDecimal big_DecMnth = inDVO.getM_bigDec();
        BigDecimal big_NjanMnth = inDVO.getM_bigNjan();
        BigDecimal big_NfebMnth = inDVO.getM_bigNfeb();
        BigDecimal big_NmarMnth = inDVO.getM_bigNmar();
        String str_PrdVolType = eventProdVolDVO.getM_strPrdVolRadio(); //_  PI-PROD-VOL-TYPE     
        BigDecimal big_ModelYear = eventProdVolDVO.getN_bigModelYear(); // model year PI-MODEL-YEAR-DATE          
        String str_DataMaintProg = "FCBFVS1"; // PI-DATA-MAINT-PROG-NO
        String str_UserInfo = requestDVO.getM_userInfoDVO().getM_strUserLogonId();
        
        try {
        	connection = getJdbcTemplateObject().getDataSource().getConnection();
            CallableStatement callableSt = connection.prepareCall(procedureCall);
            callableSt.setString(1, str_EventName);
            callableSt.setBigDecimal(2, big_EventRev);
            if(str_PrdVolType.equals("A")){
            	callableSt.setString(3, (null==str_PlantLoc || str_PlantLoc.equals("")) ? "D" : str_PlantLoc);
            }else{
            	callableSt.setString(3, null!=str_PlantLoc?str_PlantLoc:str_PlantLoc);
            }
            
            callableSt.setString(4, str_Model);
            callableSt.setString(5, str_Type);
            callableSt.setString(6, str_Option);
            callableSt.setString(7, str_catCode);
            callableSt.setBigDecimal(8, big_JanMnth);
            callableSt.setBigDecimal(9, big_FebMnth);
            callableSt.setBigDecimal(10, big_MarMnth);
            callableSt.setBigDecimal(11, big_AprMnth);
            callableSt.setBigDecimal(12, big_MayMnth);
            callableSt.setBigDecimal(13, big_JunMnth);
            callableSt.setBigDecimal(14, big_JulMnth);
            callableSt.setBigDecimal(15, big_AugMnth);
            callableSt.setBigDecimal(16, big_SepMnth);
            callableSt.setBigDecimal(17, big_OctMnth);
            callableSt.setBigDecimal(18, big_NovMnth);
            callableSt.setBigDecimal(19, big_DecMnth);
            callableSt.setBigDecimal(20, big_NjanMnth);
            callableSt.setBigDecimal(21, big_NfebMnth);
            callableSt.setBigDecimal(22, big_NmarMnth);
            callableSt.setString(23, str_PrdVolType);// vol type
            callableSt.setBigDecimal(24, big_ModelYear);
            callableSt.setString(25, str_DataMaintProg);
            callableSt.setString(26, str_UserInfo);
            callableSt.registerOutParameter(27, Types.VARCHAR);
            callableSt.registerOutParameter(28, Types.VARCHAR);
            
            callableSt.executeUpdate();
            
            if(callableSt.getString(27).equals("000000000+")){
            	status = 0; 
            }
            if(callableSt.getString(27).equals("100000011-")){
            	status = -1; 
            }
            if(callableSt.getString(27).equals("-100000011")){
            	status = -1; 
            }
        }  catch(Exception e){
        	e.printStackTrace();
        }finally {

     	   if(connection != null)
     	    try {
     	    connection.close();
     	    } catch (SQLException e) {
     	    e.printStackTrace();
     	    }
     	    }
        
    
    }
    return status;
    

   
}

public int importFileData_OLD(RequestDVO requestDVO) throws ApplicationException{ // will be removed eventually
	logger.debug("\n Entering importFileData ");
	ResponseDVO responseDVO = new ResponseDVO();
	int status =0;
    ListDVO inDVO = (ListDVO)requestDVO.getM_abstractDVO();
    ArrayList<ImportDataDVO> uploadDetailsList = (ArrayList<ImportDataDVO>) inDVO.getList();
    String sqlCode = "";
    String sqlMsg = "";
    for (ImportDataDVO importDataDVO : uploadDetailsList) {
    	logger.debug("\n Update query to execute SP 804P");
    	if(importDataDVO != null){
    		status = getJdbcTemplateObject().update(replaceSchemaNames(IMP_FILE_DATA), importDataDVO.getM_strEventName(), new BigDecimal(importDataDVO.getM_strEventRev()), importDataDVO.getM_strTGTPlantLocCode(), 
        			importDataDVO.getM_strTGTModelDevCode(), importDataDVO.getM_strMTCType(), importDataDVO.getM_strMTCOption(), importDataDVO.getM_strModelCatCode(), 
        			new BigDecimal(importDataDVO.getM_strMonthPlanQty01()), new BigDecimal(importDataDVO.getM_strMonthPlanQty02()), new BigDecimal(importDataDVO.getM_strMonthPlanQty03()), 
        			new BigDecimal(importDataDVO.getM_strMonthPlanQty04()), new BigDecimal(importDataDVO.getM_strMonthPlanQty05()), new BigDecimal(importDataDVO.getM_strMonthPlanQty06()), 
        			new BigDecimal(importDataDVO.getM_strMonthPlanQty07()), new BigDecimal(importDataDVO.getM_strMonthPlanQty08()), new BigDecimal(importDataDVO.getM_strMonthPlanQty09()), 
        			new BigDecimal(importDataDVO.getM_strMonthPlanQty10()), new BigDecimal(importDataDVO.getM_strMonthPlanQty11()), new BigDecimal(importDataDVO.getM_strMonthPlanQty12()), 
        			new BigDecimal(importDataDVO.getM_strMonthPlanQty13()), new BigDecimal(importDataDVO.getM_strMonthPlanQty14()), new BigDecimal(importDataDVO.getM_strMonthPlanQty15()),  
        			importDataDVO.getM_strProdVolType(), new BigDecimal(importDataDVO.getM_strModelYear()), "FCBFVLD", "MMT0323", sqlCode, sqlMsg);
    				
        	logger.debug("\n SP 804P done" + status);
    	}
    	
	}
    
	logger.debug("\n Exiting importFileData ");
	return status;
	}

public int importFileData(RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering importFileData ");
	ResponseDVO responseDVO = new ResponseDVO();
	int status =0;
    ListDVO inDVO = (ListDVO)requestDVO.getM_abstractDVO();
    ArrayList<ImportDataDVO> uploadDetailsList = (ArrayList<ImportDataDVO>) inDVO.getList();
    String sqlCode = "";
    String sqlMsg = "";
    String location = CLASS_NAME + ".importFileData()";
    final String procedureCalln = replaceSchemaNames(IMP_FILE_DATA);
    
    Connection connection = null;
    CallableStatement callableStn = null;
    try{
    	
    	connection = getJdbcTemplateObject().getDataSource().getConnection();
    	callableStn = connection.prepareCall(procedureCalln);
    	
    	for (ImportDataDVO importDataDVO : uploadDetailsList) {
        	logger.debug("\n Update query to execute SP 804P");
        	
        	if(importDataDVO != null){
        		callableStn.setString(1,importDataDVO.getM_strEventName());
        		callableStn.setBigDecimal(2, new BigDecimal(importDataDVO.getM_strEventRev()));
        		callableStn.setString(3,importDataDVO.getM_strTGTPlantLocCode());
        		callableStn.setString(4,importDataDVO.getM_strTGTModelDevCode());
        		callableStn.setString(5,importDataDVO.getM_strMTCType());
        		callableStn.setString(6,importDataDVO.getM_strMTCOption());
        		callableStn.setString(7,importDataDVO.getM_strModelCatCode());
        		callableStn.setBigDecimal(8,new BigDecimal(importDataDVO.getM_strMonthPlanQty01().trim()));
        		callableStn.setBigDecimal(9,new BigDecimal(importDataDVO.getM_strMonthPlanQty02().trim()));
        		callableStn.setBigDecimal(10,new BigDecimal(importDataDVO.getM_strMonthPlanQty03().trim()));
        		callableStn.setBigDecimal(11,new BigDecimal(importDataDVO.getM_strMonthPlanQty04().trim()));
        		callableStn.setBigDecimal(12,new BigDecimal(importDataDVO.getM_strMonthPlanQty05().trim()));
        		callableStn.setBigDecimal(13,new BigDecimal(importDataDVO.getM_strMonthPlanQty06().trim()));
        		callableStn.setBigDecimal(14,new BigDecimal(importDataDVO.getM_strMonthPlanQty07().trim()));
        		callableStn.setBigDecimal(15,new BigDecimal(importDataDVO.getM_strMonthPlanQty08().trim()));
        		callableStn.setBigDecimal(16,new BigDecimal(importDataDVO.getM_strMonthPlanQty09().trim()));
        		callableStn.setBigDecimal(17,new BigDecimal(importDataDVO.getM_strMonthPlanQty10().trim()));
        		callableStn.setBigDecimal(18,new BigDecimal(importDataDVO.getM_strMonthPlanQty11().trim()));
        		callableStn.setBigDecimal(19,new BigDecimal(importDataDVO.getM_strMonthPlanQty12().trim()));
        		callableStn.setBigDecimal(20,new BigDecimal(importDataDVO.getM_strMonthPlanQty13().trim()));
        		callableStn.setBigDecimal(21,new BigDecimal(importDataDVO.getM_strMonthPlanQty14().trim()));
        		callableStn.setBigDecimal(22,new BigDecimal(importDataDVO.getM_strMonthPlanQty15().trim()));
        		callableStn.setString(23,importDataDVO.getM_strProdVolType());
        		callableStn.setBigDecimal(24,new BigDecimal(importDataDVO.getM_strModelYear().trim()));
        		callableStn.setString(25,"FCBFVLD");
        		callableStn.setString(26,requestDVO.getM_userInfoDVO().getM_strUserLogonId());
        		callableStn.registerOutParameter(27, Types.VARCHAR);
        		callableStn.registerOutParameter(28, Types.VARCHAR);
        		
        	}
        	callableStn.execute();
        	returnCode = callableStn.getString(27); // sql code
        	returnMessage = callableStn.getString(28); // SQL Error message
        	logger.debug("returnCode - "+returnCode+" "+returnMessage);
        	if(null != returnCode && returnCode.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUCCESS_RETURN_CODE)
            		&& (null == returnMessage || returnMessage.trim().isEmpty())){
            	status = 0;
            } else {
            	status = -1;
            }
    	}
    	
    }catch (SQLException e) {
 	   throwDatabaseException(e);
    } finally {
    	cleanUp(connection, callableStn, null, location);
    }
    
	logger.debug("\n Exiting importFileData ");
	
	return status;
	}



public ResponseDVO getEventSecurityCode(RequestDVO requestDVO) throws ApplicationException{
	ResponseDVO responseDVO = new ResponseDVO();
	ListDVO listDVO = new ListDVO();
	List<Map<String,Object>> results = null;
	List activityCodeList = new ArrayList<String>();
	EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
	results = getJdbcTemplateObject().queryForList(CHECK_EVENT_SECURITY, new Object[] {eventDVO.getM_strEventName(), new BigDecimal(eventDVO.getM_nEventRevision())});
	BigDecimal bdMaxRevision = null;
	for(Map map : results){
		
		activityCodeList.add(map.get("UPD_ACTIVITY_CODE").toString().trim());
		
	}
	listDVO.setList(activityCodeList);
    responseDVO.setM_abstractDVO(listDVO);
	return responseDVO;
	
}

public ResponseDVO getAdjAmtLoadDt_MPCE(RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering getAdjAmtLoadDt_MPCE()");
	String location = CLASS_NAME + ".getAdjAmtLoadDt_MPCE()";
    responseDVO = new ResponseDVO();
    EventPartCostDVO AdjAmtLdDtOut = new EventPartCostDVO();
    
    EventPartCostDVO inDVO = (EventPartCostDVO)requestDVO.getM_abstractDVO();
    String str_EventName = inDVO.getM_strEventName();
    BigDecimal big_EventRev = inDVO.getM_bigEventRev();
    String str_PartNumber = inDVO.getM_strPartNo();
    String str_PartColor = inDVO.getM_strPartColor();
    String str_SupplierNo = inDVO.getM_nSupplierNumber();
    String str_HamPlant = inDVO.getM_strPlantLoc();
    
    DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT);
    final String procedureCalln = replaceSchemaNames("{call --PROC_SCHEMA--.FCS624P(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}");
    
    Connection connection = null;
    CallableStatement callableStn = null;
    try{
   //Get Connection instance from dataSource
    connection = getJdbcTemplateObject().getDataSource().getConnection();
	callableStn = connection.prepareCall(procedureCalln);
	callableStn.setString(1, str_EventName);
	callableStn.setBigDecimal(2, big_EventRev);
	callableStn.setString(3, str_PartNumber);
	callableStn.setString(4, str_PartColor);
	callableStn.setString(5, str_SupplierNo);
	callableStn.setString(6, str_HamPlant);
	callableStn.setString(7, "FCEPCD2");
	callableStn.setString(8, requestDVO.getM_userInfoDVO().getM_strUserLogonId());
	callableStn.setBigDecimal(9, new BigDecimal(0));
	callableStn.setBigDecimal(10, new BigDecimal(0));
	callableStn.setBigDecimal(11, new BigDecimal(0));
	callableStn.setBigDecimal(12, new BigDecimal(0));
	callableStn.setBigDecimal(13, new BigDecimal(0));
	callableStn.setBigDecimal(14, new BigDecimal(0));
	callableStn.setBigDecimal(15, new BigDecimal(0));
	callableStn.setBigDecimal(16, new BigDecimal(0));
	callableStn.setBigDecimal(17, new BigDecimal(0));
	callableStn.setBigDecimal(18, new BigDecimal(0));
	callableStn.setBigDecimal(19, new BigDecimal(0));
	callableStn.setBigDecimal(20, new BigDecimal(0));
	callableStn.setBigDecimal(21, new BigDecimal(0));
	callableStn.setBigDecimal(22, new BigDecimal(0));
	callableStn.setBigDecimal(23, new BigDecimal(0));
	callableStn.setBigDecimal(24, new BigDecimal(0));
	callableStn.setBigDecimal(25, new BigDecimal(0));
	callableStn.setBigDecimal(26, new BigDecimal(0));
	callableStn.setString(27, "");
	callableStn.setString(28, "");
	callableStn.setString(29, "");
	callableStn.setString(30, "");
	
	callableStn.registerOutParameter(9, Types.DECIMAL); //BC_COST_AMT
	callableStn.registerOutParameter(10, Types.DECIMAL); //PBC_COST_AMT
    callableStn.registerOutParameter(11, Types.DECIMAL);	// AC_COST_AMT
    callableStn.registerOutParameter(12, Types.DECIMAL);	//PQPC
    callableStn.registerOutParameter(13, Types.DECIMAL);	//QQPC
    callableStn.registerOutParameter(14, Types.DECIMAL); //evt load date
    callableStn.registerOutParameter(15, Types.DECIMAL);
    callableStn.registerOutParameter(16, Types.DECIMAL);
    callableStn.registerOutParameter(17, Types.DECIMAL);
    callableStn.registerOutParameter(18, Types.DECIMAL);
    callableStn.registerOutParameter(19, Types.DECIMAL);
    callableStn.registerOutParameter(20, Types.DECIMAL);
    callableStn.registerOutParameter(21, Types.DECIMAL);
    callableStn.registerOutParameter(22, Types.DECIMAL);
    callableStn.registerOutParameter(23, Types.DECIMAL);
    callableStn.registerOutParameter(24, Types.DECIMAL);
    callableStn.registerOutParameter(25, Types.DECIMAL);
    callableStn.registerOutParameter(26, Types.DECIMAL);
    callableStn.registerOutParameter(27, Types.VARCHAR);
    callableStn.registerOutParameter(28, Types.VARCHAR);
    callableStn.registerOutParameter(29, Types.VARCHAR);
    callableStn.registerOutParameter(30, Types.VARCHAR);
	
	boolean rsn = callableStn.execute();
	AdjAmtLdDtOut.setM_strBaseCost(df.format(callableStn.getBigDecimal(9)!=null ? callableStn.getBigDecimal(9) : new BigDecimal(0))); // BC_COST_AMT
	AdjAmtLdDtOut.setM_strProcessBaseCostInYen(df.format(callableStn.getBigDecimal(10)!=null ? callableStn.getBigDecimal(10) : new BigDecimal(0))); //BC_COST_AMT_YEN
	AdjAmtLdDtOut.setM_strNewCost(df.format(callableStn.getBigDecimal(11)!=null ? callableStn.getBigDecimal(11) : new BigDecimal(0))); // PROC_END_COST
	AdjAmtLdDtOut.setM_strProcessEndCostInYen(df.format(callableStn.getBigDecimal(12)!=null ? callableStn.getBigDecimal(12) : new BigDecimal(0))); //PROC_END_COST_YEN
	
	AdjAmtLdDtOut.setM_strPurchaseBaseCost(df.format(callableStn.getBigDecimal(13)!=null ? callableStn.getBigDecimal(13) : new BigDecimal(0))); // PUR_BC_COST
	AdjAmtLdDtOut.setM_strPurchaseBaseCostInYen(df.format(callableStn.getBigDecimal(14)!=null ? callableStn.getBigDecimal(14) : new BigDecimal(0))); //PUR_BC_COST_YEN
	AdjAmtLdDtOut.setM_strPurchaseEndCost(df.format(callableStn.getBigDecimal(15)!=null ? callableStn.getBigDecimal(15) : new BigDecimal(0))); // PUR_END_COST
	AdjAmtLdDtOut.setM_strPurchaseEndCostInYen(df.format(callableStn.getBigDecimal(16)!=null ? callableStn.getBigDecimal(16) : new BigDecimal(0))); //PUR_END_COST_YEN
	
	BigDecimal adjAmt = callableStn.getBigDecimal(17); // AC_COST_AMT
	if(null == adjAmt){
		adjAmt = new BigDecimal(0);
	}
	AdjAmtLdDtOut.setM_strAdjAmtReview(df.format(adjAmt)); // AC_COST_AMT
	
	BigDecimal adjAmtYen = callableStn.getBigDecimal(18); 
	if(null == adjAmtYen){
		adjAmtYen = new BigDecimal(0);
	}
	AdjAmtLdDtOut.setM_strAdjAmtReviewInYen(df.format(adjAmtYen));
	
	AdjAmtLdDtOut.setM_strPartQuoteProcess(df.format(callableStn.getBigDecimal(19)!=null ? callableStn.getBigDecimal(19) : new BigDecimal(0))); // PQPC
	AdjAmtLdDtOut.setM_strPartQuoteProcessInYen(df.format(callableStn.getBigDecimal(20)!=null ? callableStn.getBigDecimal(20) : new BigDecimal(0))); // PQPC_YEN
	AdjAmtLdDtOut.setM_strPartQuotePurchase(df.format
		(callableStn.getBigDecimal(21)!=null ? callableStn.getBigDecimal(21) : new BigDecimal(0)));//QQPC
	AdjAmtLdDtOut.setM_strPartQuotePurchaseInYen(df.format(callableStn.getBigDecimal(22)!=null ? callableStn.getBigDecimal(22) : new BigDecimal(0)));//QQPC_YEN
	
	AdjAmtLdDtOut.setM_strTBA(df.format(callableStn.getBigDecimal(23)!=null ? callableStn.getBigDecimal(23) : new BigDecimal(0))); //PROCESS_TBA
	AdjAmtLdDtOut.setM_strProcessTbaInYen(df.format(callableStn.getBigDecimal(24)!=null ? callableStn.getBigDecimal(24) : new BigDecimal(0))); // PROCESS_TBA_YEN
	AdjAmtLdDtOut.setM_strPurchaseTba(df.format(callableStn.getBigDecimal(25)!=null ? callableStn.getBigDecimal(25) : new BigDecimal(0)));//PURCHASE_TBA
	AdjAmtLdDtOut.setM_strPurchaseTbaInYen(df.format(callableStn.getBigDecimal(26)!=null ? callableStn.getBigDecimal(26) : new BigDecimal(0)));//PURCHASE_TBA_YEN
	
	AdjAmtLdDtOut.setM_strEventLoadDate(null != callableStn.getString(27)? callableStn.getString(27) : ""); // EVENT_LOAD_DATE
	AdjAmtLdDtOut.setM_strAcCommentText(null != callableStn.getString(28)? callableStn.getString(28) : ""); // AC_COMMENT_TEXT
	callableStn.getString(29); // sql code
	callableStn.getString(30); // SQL Error message
 
  }catch (SQLException e) {
	   throwDatabaseException(e);
  } finally {
	  cleanUp(connection, callableStn, null, location);
  }
	
    responseDVO.setM_abstractDVO(AdjAmtLdDtOut);
	return responseDVO;
}

	public ResponseDVO getAdjAmtLoadDt_E2CE(RequestDVO requestDVO) throws ApplicationException {
		logger.debug("\n Entering getAdjAmtLoadDt_E2CE()");
		String location = CLASS_NAME + ".getAdjAmtLoadDt_E2CE()";
		responseDVO = new ResponseDVO();
		EventPartCostDVO partCostDVO = new EventPartCostDVO();

		EventPartCostDVO inDVO = (EventPartCostDVO) requestDVO.getM_abstractDVO();
		String str_EventName = inDVO.getM_strEventName();
		BigDecimal big_EventRev = inDVO.getM_bigEventRev();
		String str_PartNumber = inDVO.getM_strPartNo();
		String str_PartColor = inDVO.getM_strPartColor();
		String str_SupplierNo = inDVO.getM_nSupplierNumber();
		String str_HamPlant = inDVO.getM_strPlantLoc();

		final String procedureCalln = replaceSchemaNames("{call --PROC_SCHEMA--.FCS711P(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}");
		Connection connection = null;
		CallableStatement callableStn = null;
		try {
			// Get Connection instance from dataSource
			connection = getJdbcTemplateObject().getDataSource().getConnection();
			callableStn = connection.prepareCall(procedureCalln);
			callableStn.setString(1, str_EventName);
			callableStn.setBigDecimal(2, big_EventRev);
			callableStn.setString(3, str_PartNumber);
			callableStn.setString(4, str_PartColor);
			callableStn.setString(5, str_SupplierNo);
			callableStn.setString(6, str_HamPlant);
			callableStn.setString(7, "FCS711P");
			callableStn.setString(8, requestDVO.getM_userInfoDVO().getM_strUserLogonId());
			callableStn.setBigDecimal(9, new BigDecimal(0));
			callableStn.setBigDecimal(10, new BigDecimal(0));
			callableStn.setBigDecimal(11, new BigDecimal(0));
			callableStn.setBigDecimal(12, new BigDecimal(0));
			callableStn.setBigDecimal(13, new BigDecimal(0));
			callableStn.setBigDecimal(14, new BigDecimal(0));
			callableStn.setBigDecimal(15, new BigDecimal(0));
			callableStn.setBigDecimal(16, new BigDecimal(0));
			callableStn.setBigDecimal(17, new BigDecimal(0));
			callableStn.setBigDecimal(18, new BigDecimal(0));
			callableStn.setBigDecimal(19, new BigDecimal(0));
			callableStn.setBigDecimal(20, new BigDecimal(0));
			
			callableStn.setString(21, "");
			callableStn.setString(22, "");
			callableStn.setString(23, "");
			callableStn.setString(24, "");

			callableStn.registerOutParameter(9, Types.DECIMAL); // e2 cost
			callableStn.registerOutParameter(10, Types.DECIMAL); // e2 cost jpy
			callableStn.registerOutParameter(11, Types.DECIMAL); // AC_COST
			callableStn.registerOutParameter(12, Types.DECIMAL); // ac cost yen
			callableStn.registerOutParameter(13, Types.DECIMAL); // curr month cost chgs
			callableStn.registerOutParameter(14, Types.DECIMAL); // curr month cost chgs yen
																	// 
			callableStn.registerOutParameter(15, Types.DECIMAL); //adjusted e2 cost
			callableStn.registerOutParameter(16, Types.DECIMAL); //adjusted e2 cost yen
			callableStn.registerOutParameter(17, Types.DECIMAL); // mpc end cost
			callableStn.registerOutParameter(18, Types.DECIMAL); // mpc end cost yen
			callableStn.registerOutParameter(19, Types.DECIMAL); //tba cost
			callableStn.registerOutParameter(20, Types.DECIMAL); //tba cost yen
			callableStn.registerOutParameter(21, Types.VARCHAR); //load date
			callableStn.registerOutParameter(22, Types.VARCHAR); // ac comment
			callableStn.registerOutParameter(23, Types.VARCHAR); //sql code 
			callableStn.registerOutParameter(24, Types.VARCHAR); // err msg

			boolean rsn = callableStn.execute();
			partCostDVO.setM_strE2Cost(callableStn.getBigDecimal(9) != null ? callableStn.getBigDecimal(9).toString(): "0"); 
			partCostDVO.setM_strE2CostInYen(callableStn.getBigDecimal(10) != null ? callableStn.getBigDecimal(10).toString() : "0"); 
			partCostDVO.setM_strAdjAmtReview(callableStn.getBigDecimal(11) != null ? callableStn.getBigDecimal(11).toString(): "0"); 
			partCostDVO.setM_strAdjAmtReviewInYen(callableStn.getBigDecimal(12) != null ? callableStn.getBigDecimal(12).toString() : "0"); 

			partCostDVO.setM_strCurrMnthCstChng(callableStn.getBigDecimal(13) != null ? callableStn.getBigDecimal(13).toString() : "0"); 
			partCostDVO.setM_strCurrMnthCstChngInYen(callableStn.getBigDecimal(14) != null ? callableStn.getBigDecimal(14).toString() : "0"); 
			partCostDVO.setM_strAdjustedE2Cost(callableStn.getBigDecimal(15) != null ? callableStn.getBigDecimal(15).toString(): "0"); 
			partCostDVO.setM_strAdjustedE2CostInYen(callableStn.getBigDecimal(16) != null ? callableStn.getBigDecimal(16).toString() : "0"); 

			partCostDVO.setM_strMonthlyEndCost(callableStn.getBigDecimal(17) != null ? callableStn.getBigDecimal(17).toString() : "0"); 
			partCostDVO.setM_strMonthlyEndCostInYen(callableStn.getBigDecimal(18) != null ? callableStn.getBigDecimal(18).toString() : "0"); 
			partCostDVO.setM_strTBA(callableStn.getBigDecimal(19) != null ? callableStn.getBigDecimal(19).toString(): "0"); 
			partCostDVO.setM_strTBAInYen(callableStn.getBigDecimal(20) != null ? callableStn.getBigDecimal(20).toString(): "0"); 

			partCostDVO.setM_strEventLoadDate(null != callableStn.getString(21) ? callableStn.getString(21) : ""); // EVENT_LOAD_DATE
			partCostDVO.setM_strAcCommentText(null != callableStn.getString(22) ? callableStn.getString(22) : ""); // AC_COMMENT_TEXT
			callableStn.getString(23); // sql code
			callableStn.getString(24); // SQL Error message

		} catch (SQLException e) {
			throwDatabaseException(e);
		} finally {
			cleanUp(connection, callableStn, null, location);
		}
		responseDVO.setM_abstractDVO(partCostDVO);
		return responseDVO;
}


class SortEventCostChg implements Comparator<ReviewEventCostChangesDVO>{
    @Override
    public int compare(ReviewEventCostChangesDVO e1, ReviewEventCostChangesDVO e2) {
    	 if (e1.getM_bigCostChangeAmt() == null) {
    	        return (e2.getM_bigCostChangeAmt() == null) ? 0 : -1;
    	    }
    	    if (e2.getM_bigCostChangeAmt() == null) {
    	        return 1;
    	    }
    	    return e2.getM_bigCostChangeAmt().compareTo(e1.getM_bigCostChangeAmt());
    }
}

class SortEventCode implements Comparator<ReviewEventCostChangesDVO>{
    @Override
    public int compare(ReviewEventCostChangesDVO e1, ReviewEventCostChangesDVO e2) {
    	 if (e1.getM_strCostChangeCode() == null) {
    	        return (e2.getM_strCostChangeCode() == null) ? 0 : -1;
    	    }
    	    if (e2.getM_strCostChangeCode() == null) {
    	        return 1;
    	    }
    	    return e2.getM_strCostChangeCode().compareTo(e1.getM_strCostChangeCode());
    }
}

/**
 * Project Id: PR03601 CART 2 Phase 2.
 * Changes done as part of Use case: 22 - Perform Cost Maintenance
 * This method if underlying event is associated with Budget event
 * @param requestDVO
 * @return
 */
public String[] validateActEventIsAttachedToBudget(RequestDVO requestDVO){
	
	logger.debug("\n Entering validateActEventIsAttachedToBudget ");
	List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
	String[] eventDetails = new String[2];
	
	if(null != requestDVO){
		EventPartCostDVO epDVO = (EventPartCostDVO)requestDVO.getM_abstractDVO();
		if(!Utility.isStringNullOrEmpty(epDVO.getM_strEventName())){
			resultList = getJdbcTemplateObject().queryForList(CHECK_ACTEVENT_INANYPRIOR_EVENT , new Object[]{epDVO.getM_strEventName() , epDVO.getM_bigEventRev()});  
			for(Map<String , Object> result : resultList){
				eventDetails[0] = Utility.convertNullToBlank(Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.PH_COST_EVENT_NAME))));
				eventDetails[1] = Utility.convertNullToBlank(Utility.trimStringValue(String.valueOf(result.get("EVENT_REV_NO"))));
				break;
			}
		}
	}
	logger.debug("\n Exiting validateActEventIsAttachedToBudget ");
	return eventDetails;
}

/**
 * Project Id: PR03601 CART 2 Phase 2.
 * Changes done as part of Use case: 22 - Perform Cost Maintenance
 * This method checks if the underlying is frozen or not
 * @param eventName
 * @param revNo
 * @return
 */
public String eventFreezeCheck(String eventName, Integer revNo){
	
	logger.debug("\n Entering eventFreezeCheck ");
	List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
	String type = null;
	
	if(!Utility.isStringNullOrEmpty(eventName)){
		resultList = getJdbcTemplateObject().queryForList(FREEZE_CHECK_QUERY , new Object[]{eventName , revNo});  
		for(Map<String , Object> result : resultList){
			type = Utility.convertNullToBlank(
					Utility.trimStringValue(String.valueOf(result.get(ApplicationConstantsIF.APP_CONSTANTS.UPD_ACTIVITY_CODE_COLUMN))));
			break;
		}
	}
	logger.debug("\n Exiting eventFreezeCheck ");
	return type;
}




/**
 * Project Id: PR03601 CART 2 Phase 2.
 * Changes done as part of Use case: 22 - Perform Cost Maintenance
 * This method retrieves quote number 
 * @param requestDVO
 * @return
 */
public String getQuoteNumber(RequestDVO requestDVO){
	logger.debug("\n Entering getQuoteNumber ");
	List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
	String quoteNo = null;
	
	if(null != requestDVO){
		EventPartCostDVO epDVO = (EventPartCostDVO)requestDVO.getM_abstractDVO();
		Date effDate = epDVO.getM_dateBegEffDate()!=null ? Utility.convertUtilDateToSqlDate(epDVO.getM_dateBegEffDate()) : null;
			resultList = getJdbcTemplateObject().queryForList(GET_QUOTE_NO , new Object[]{epDVO.getM_strPartNo(), epDVO.getM_nSupplierNumber(), epDVO.getM_strPlantLoc(), effDate});  
			for(Map<String , Object> result : resultList){
				quoteNo = Utility.convertNullToBlank(
						Utility.trimStringValue(String.valueOf(result.get("QUOTE_NO"))));
				break;
			}
	}
	logger.debug("\n Exiting getQuoteNumber ");
	return quoteNo;
}



/**
 * Project Id: PR03601 CART 2 Phase 2.
 * Changes done as part of Use case: 22 - Perform Cost Maintenance
 * This method retrieves comments for the given quote no
 * @param requestDVO
 * @return
 */
public String getQuoteComments(String quoteNo){
	logger.debug("\n Entering getQuoteComments ");
	List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
	String quoteComment = "";
	
	resultList = getJdbcTemplateObject().queryForList(replaceSchemaNames(GET_QUOTE_COMMENTS) , new Object[]{quoteNo});  
	int cnt = 0;
	for(Map<String , Object> result : resultList){
		if(!Utility.isStringNullOrEmpty(String.valueOf(result.get("BUYER_SUPLR_COMMNT"))))
			quoteComment = quoteComment + (++cnt) +". " +Utility.convertNullToBlank(Utility.trimStringValue(String.valueOf(result.get("BUYER_SUPLR_COMMNT")))) +".  ";
	}
	logger.debug("\n Exiting getQuoteComments ");
	
	return quoteComment;
}

/**
 * Project Id: PR03601 CART 2 Phase 2.
 * Changes done as part of Use case: 22 - Perform Cost Maintenance
 * This method applies cost changes to the non-frozen Budget event attached to an ACT event
 * @param requestDVO
 * @return
 * @throws ApplicationException
 */
public boolean applyCostChangesToAttachedBudgetEvt(RequestDVO requestDVO) throws ApplicationException {

	List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
	EventPartCostDVO inDVO = new EventPartCostDVO();
	UserInfoDVO userInfoDVO = requestDVO.getM_userInfoDVO();
	List<ReviewEventCostChangesDVO> m_lReviewEventCostChgList = new ArrayList<ReviewEventCostChangesDVO>();
	
	HashMap hmpReviewCostMap = new HashMap();
    HashMapDVO hmpMapDVO = (HashMapDVO)requestDVO.getM_abstractDVO();
    hmpReviewCostMap  = hmpMapDVO.getM_hmpMap();
	
	m_lReviewEventCostChgList = (ArrayList<ReviewEventCostChangesDVO>)hmpReviewCostMap.get(ApplicationConstantsIF.HMAP_KEY.REVIEW_COST_CHANGES_DT);
	inDVO = (EventPartCostDVO)hmpReviewCostMap.get(ApplicationConstantsIF.HMAP_KEY.SELECTED_EVENT_PART_COST_DVO);
	boolean isSuccess = false;
	
	try {
		RequestDVO requestDVO2 = new RequestDVO();
		requestDVO2.setM_userInfoDVO(userInfoDVO);
		requestDVO2.setM_abstractDVO(inDVO);
		Object[] rates = getExchangeRatesJPY(requestDVO2);
		BigDecimal exRate = (BigDecimal) rates[0];
		BigDecimal fobRate = (BigDecimal) rates[1];
		BigDecimal costChngAmtJpy = new BigDecimal(0.0000);
		DecimalFormat df = new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT); 
		
		for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
			 BigDecimal oldBfcAmt = null, newMccAmt, newMccAmtJpy;
			 newMccAmt = costChangesDVO.getM_bigCostChangeAmt();
			 
			 BigDecimal toBeUpdatedAmt = new BigDecimal(0.0000);
			 BigDecimal toBeUpdatedAmtJpy = new BigDecimal(0.0000);
			 boolean oldMccExists = false;
			 BigDecimal oldMccAmt = null; 
			 BigDecimal delta = null;
			 boolean increaseInMcc = false;
			 int rowUpdated;
			 Date effDate = costChangesDVO.getM_strNewQuoteDate()!=null ? Utility.convertStringToSqlDate(costChangesDVO.getM_strNewQuoteDate(), "MM/dd/yyyy") : null;
			 Date actQuoteEffDate = costChangesDVO.getM_strActQuoteDate()!=null ? Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy") : null;
			 
			 //check if MCC exists
			 resultList = getJdbcTemplateObject().queryForList(GET_MCC_FOR_BUDGET, new Object[]{inDVO.getM_strAttachedBudgetEvt(), inDVO.getM_budgetEvtRev(), 
						 inDVO.getM_strPartNo(), inDVO.getM_nSupplierNumber(), inDVO.getM_strPlantLoc(), costChangesDVO.getM_strCostChangeCode(), actQuoteEffDate});
			 
			 for(Map<String , Object> res : resultList){
				oldMccAmt = (BigDecimal) res.get("COST_CHANGE_AMT");
				break;
			 }
			 oldMccExists = oldMccAmt!=null ? true : false;
			 
			 //check if BFC exists
			 resultList = getJdbcTemplateObject().queryForList(GET_BUDGET_FORECAST_COST, new Object[]{inDVO.getM_strAttachedBudgetEvt(), inDVO.getM_budgetEvtRev(), 
					 inDVO.getM_strPartNo(), inDVO.getM_nSupplierNumber(), inDVO.getM_strPlantLoc(), costChangesDVO.getM_strCostChangeCode(), actQuoteEffDate});
			 
			 for(Map<String , Object> result : resultList){
				oldBfcAmt = (BigDecimal) result.get("COST_CHANGE_AMT");
				break;
			 }
			 
			 if(oldMccAmt!=null){
				if(newMccAmt.compareTo(oldMccAmt) > 0){
					delta = newMccAmt.subtract(oldMccAmt);
					increaseInMcc = true;
				}
				else if(newMccAmt.compareTo(oldMccAmt) < 0){
					delta = oldMccAmt.subtract(newMccAmt);
					increaseInMcc = false;
				}
				
				if(delta!=null && oldBfcAmt!=null){
					if(oldBfcAmt.compareTo(delta) > 0){ //if delta < BFC
						if(increaseInMcc)
							toBeUpdatedAmt =  oldBfcAmt.subtract(delta);
						else
							toBeUpdatedAmt = oldBfcAmt.add(delta);
						
						toBeUpdatedAmtJpy = toBeUpdatedAmt.multiply(exRate).divide(fobRate, 5, RoundingMode.HALF_UP);
						rowUpdated = getJdbcTemplateObject().update(UPDATE_BUDGET_FORECAST_COST, new Object[]{toBeUpdatedAmt, toBeUpdatedAmtJpy, userInfoDVO.getM_strUserLogonId(), inDVO.getM_strAttachedBudgetEvt(), inDVO.getM_budgetEvtRev(), 
								inDVO.getM_strPartNo(), inDVO.getM_nSupplierNumber(), inDVO.getM_strPlantLoc(), costChangesDVO.getM_strCostChangeCode(), effDate});
					}
					else{
						//delete BFC record
						rowUpdated = getJdbcTemplateObject().update(DELETE_BUDGET_FORECAST_COST, new Object[]{inDVO.getM_strAttachedBudgetEvt(), inDVO.getM_budgetEvtRev(), 
									 inDVO.getM_strPartNo(), inDVO.getM_nSupplierNumber(), inDVO.getM_strPlantLoc(), costChangesDVO.getM_strCostChangeCode(), actQuoteEffDate});
					}
				}
				
				if(newMccAmt.compareTo(new BigDecimal(0))!=0){
					if(newMccAmt.compareTo(oldMccAmt) != 0 ){
						newMccAmtJpy = newMccAmt.multiply(exRate).divide(fobRate, 5, RoundingMode.HALF_UP);
						rowUpdated = getJdbcTemplateObject().update(UPDATE_MCC_FOR_BUDGET, new Object[]{newMccAmt, newMccAmtJpy, userInfoDVO.getM_strUserLogonId(), inDVO.getM_strAttachedBudgetEvt(), inDVO.getM_budgetEvtRev(), 
				 						inDVO.getM_strPartNo(), inDVO.getM_nSupplierNumber(), inDVO.getM_strPlantLoc(), costChangesDVO.getM_strCostChangeCode(), effDate});
					}
				}
				else{
					//delete the MCC if cost change amount = 0
					rowUpdated = getJdbcTemplateObject().update(DELETE_BUDGET_MCC, new Object[]{inDVO.getM_strAttachedBudgetEvt(), inDVO.getM_budgetEvtRev(), 
							 inDVO.getM_strPartNo(), inDVO.getM_nSupplierNumber(), inDVO.getM_strPlantLoc(), costChangesDVO.getM_strOrigCostChangeCode(), actQuoteEffDate});
				}
			 }
			 else {
				 if(newMccAmt.compareTo(new BigDecimal(0))!=0){
					 newMccAmtJpy = newMccAmt.multiply(exRate).divide(fobRate, 5, RoundingMode.HALF_UP);
					 rowUpdated = getJdbcTemplateObject().update(INSERT_MCC_FOR_BUDGET, new Object[]{inDVO.getM_strAttachedBudgetEvt(), inDVO.getM_budgetEvtRev(), 
				 			inDVO.getM_strPartNo(), inDVO.getM_strPartColor()==null ? "" : inDVO.getM_strPartColor(), inDVO.getM_strPlantLoc(), inDVO.getM_nSupplierNumber(), effDate, "MCC", costChangesDVO.getM_strCostChangeCode(),
				 			newMccAmt, effDate, userInfoDVO.getM_strUserLogonId(), "FCEPCD3", "USD", costChangesDVO.getM_strComment()==null ? "" : costChangesDVO.getM_strComment(), newMccAmtJpy});
				 }
			 }
		} 
		isSuccess = true;
	}
	catch (Exception e) {
		throwDatabaseException(e);
	}
	return isSuccess;
}

/**
 * Project Id: PR03601 CART 2 Phase 2.
 * Changes done as part of Use case: 22 - Perform Cost Maintenance
 * This method retrieves Exchange rates and FOB rates for ACT event
 * @param requestDVO
 * @return
 * @throws ApplicationException
 */
public Object[] getExchangeRatesJPY_MPC(RequestDVO requestDVO) throws ApplicationException {
	logger.debug("\n Entering EventProcessingDAO.getExchangeRatesJPY_MPC()");

	EventPartCostDVO partCostDVO = (EventPartCostDVO) requestDVO.getM_abstractDVO();
	List<Map<String, Object>> results = null;
	List<ReportSubmitDVO> outList = new ArrayList<ReportSubmitDVO>();
	String toCurrency = partCostDVO.getM_strToCurrency(), fromCurrency = partCostDVO.getM_strFromCurrency();
	Timestamp dateFromEEM1;
	BigDecimal exRate = new BigDecimal(1.0000);
	BigDecimal fobRate = new BigDecimal(1.0000);
	
	try {
	
		dateFromEEM1=getJdbcTemplateObject().queryForObject(GET_END_DATE_FCEEM1_EXCHANGE_RATE,
				 new Object[]{partCostDVO.getM_strEventName(), partCostDVO.getM_bigEventRev()},java.sql.Timestamp.class);
		
		if(dateFromEEM1 == null){
			dateFromEEM1=getJdbcTemplateObject().queryForObject(GET_END_DATE_FCEAD1_EXCHANGE_RATE,
					 new Object[]{partCostDVO.getM_strEventName(), partCostDVO.getM_bigEventRev()},java.sql.Timestamp.class);
		}
		
		if(dateFromEEM1 != null){
			Calendar cl=Calendar.getInstance();
			cl.setTimeInMillis(dateFromEEM1.getTime());
			String monthnumber=String.valueOf(cl.get(cl.MONTH) + 1);
			if(cl.get(cl.MONTH)+1<10)
				monthnumber="0"+(cl.get(cl.MONTH)+1);
			
			results = getJdbcTemplateObject().queryForList(GET_EXCHANGE_RATES_FOR_JPY, 
				new Object[]{Utility.convertYearMonthToKIYear(cl.get(cl.YEAR), cl.get(cl.MONTH)+1), monthnumber, toCurrency, fromCurrency});
			
			for (Map map : results) {
				exRate = (BigDecimal)map.get("EXCHANGE_RATE_AMT");
				fobRate = (BigDecimal)map.get("FOB_RATE");
				break;
			}
		}
	}
	catch (Exception e) {
		throwDatabaseException(e);
	}

	logger.debug("\n Exiting EventProcessingDAO.getExchangeRatesJPY_MPC()");
	return new Object[]{exRate, fobRate};

}

/**
  * Project Id: PR03601 CART 2 Phase 2.
 * Changes done as part of Use case: 22 - Perform Cost Maintenance
 * This method retrieves Exchange rates and FOB rates for Budget event
 * @param requestDVO
 * @return
 * @throws ApplicationException
 */
public Object[] getExchangeRatesJPY(RequestDVO requestDVO) throws ApplicationException {
	logger.debug("\n Entering EventProcessingDAO.getExchangeRatesJPY()");

	EventPartCostDVO partCostDVO = (EventPartCostDVO) requestDVO.getM_abstractDVO();
	String str_CmsItemCode  = partCostDVO.getM_strItemEventCode();
	List<Map<String, Object>> results = null;
	List<ReportSubmitDVO> outList = new ArrayList<ReportSubmitDVO>();
	String toCurrency = partCostDVO.getM_strToCurrency(), fromCurrency = partCostDVO.getM_strFromCurrency();
	Timestamp dateFromEEM1;
	BigDecimal exRate = new BigDecimal(1.0000);
	BigDecimal fobRate = new BigDecimal(1.0000);
	
	try{
		String eventName = partCostDVO.getM_strEventName();
		BigDecimal eventRev = partCostDVO.getM_bigEventRev();
		
		if("BUCE".equals(str_CmsItemCode)){
			eventName = partCostDVO.getM_strAttachedBudgetEvt();
			eventRev = partCostDVO.getM_budgetEvtRev();
		}
		
		dateFromEEM1=getJdbcTemplateObject().queryForObject(GET_END_DATE_FCEAD1,
				 new Object[]{eventName, eventRev},java.sql.Timestamp.class);
		
		if(dateFromEEM1 != null){
			Calendar cl=Calendar.getInstance();
			cl.setTimeInMillis(dateFromEEM1.getTime());
			String monthnumber=String.valueOf(cl.get(cl.MONTH) + 1);
			if(cl.get(cl.MONTH)+1<10)
				monthnumber="0"+(cl.get(cl.MONTH)+1);
			
			results = getJdbcTemplateObject().queryForList(GET_EXCHANGE_RATES_FOR_JPY, 
				new Object[]{Utility.convertYearMonthToKIYear(cl.get(cl.YEAR), cl.get(cl.MONTH)+1), monthnumber, toCurrency, fromCurrency});
			
			for (Map map : results) {
				exRate = (BigDecimal)map.get("EXCHANGE_RATE_AMT");
				fobRate = (BigDecimal)map.get("FOB_RATE");
				break;
			}
		}
	}
	catch (Exception e) {
		throwDatabaseException(e);
	}
	logger.debug("\n Exiting EventProcessingDAO.getExchangeRatesJPY()");
	return new Object[]{exRate, fobRate};

}

/**
 * This method retrieves part details based on the searh criteria for a given E2CE event
 * @param requestDVO
 * @return
 * @throws ApplicationException
 */
public ResponseDVO searchEventPartCost_E2CE(RequestDVO requestDVO) throws ApplicationException{
	
	logger.debug("\n Entering EventProcessingDAO.searchEventPartCost_E2CE()");
	String location = CLASS_NAME + ".searchEventPartCost_E2CE";
	
	responseDVO = new ResponseDVO();
    ListDVO listDVO = new ListDVO();
    List<EventPartCostDVO> arlEventPartCostOutList = new ArrayList<EventPartCostDVO>();
    
    EventPartCostFindDVO inDVO = (EventPartCostFindDVO)requestDVO.getM_abstractDVO();
    
    String str_ItemCode = inDVO.getM_strCmsItemCode();
    String str_EventName = inDVO.getM_strEventName();
    BigDecimal big_EventRev = inDVO.getM_bigEventRev();
    String str_PartNumber = inDVO.getM_strPartNo();
    String str_PartColor = inDVO.getM_strPartColor();
    String str_SupplierNo = inDVO.getM_SupplierNumber();
    String str_ProcGrp = inDVO.getM_strProcGroup(); //proc grp
    String str_PaymentCurrIso = inDVO.getM_strPaymentCurrency(); //isocurrency
    String str_HamPlant = inDVO.getM_strPlantLoc();
    String str_DataMaintProg = "FCS710P";
    String str_MainLogonId = requestDVO.getM_userInfoDVO().getM_strUserLogonId();
    
    String str_EventDesc = inDVO.getM_strEventDesc();
    String str_DesignSect = inDVO.getM_strDesignSect();
    String str_CarryExclusive = inDVO.getM_strCarryExclusive();
    String str_CostCat = inDVO.getM_strCostCategory();
        
    final String procedureCall = replaceSchemaNames("{call --PROC_SCHEMA--.FCS710P(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}");
    Connection connection = null;
    CallableStatement callableSt = null;
    ResultSet rs = null;
	try {
	   //Get Connection instance from dataSource
	    connection = getJdbcTemplateObject().getDataSource().getConnection();
	    callableSt = connection.prepareCall(procedureCall);
	    
	    callableSt.setString(1, str_EventName);
	    callableSt.setBigDecimal(2, big_EventRev);
	    callableSt.setString(3, str_PartNumber);
	    callableSt.setString(4, str_PartColor);
	    callableSt.setString(5, str_HamPlant);
	    callableSt.setString(6, str_SupplierNo);
	    callableSt.setString(7, str_PaymentCurrIso); //Iso Currency
	    callableSt.setString(8, inDVO.getM_strProcGroup()!= null ? inDVO.getM_strProcGroup() : "");
	    callableSt.setString(9, str_DesignSect!= null ? str_DesignSect : ""); //Design Section
	    callableSt.setString(10, str_CarryExclusive!= null ? str_CarryExclusive : ""); //Carry/Exclusive
	    callableSt.setString(11, str_CostCat!=null ? str_CostCat : ""); //Cost cat code
	    callableSt.setString(12, str_DataMaintProg);
	    callableSt.setString(13, requestDVO.getM_userInfoDVO().getM_strUserLogonId()); 
	    callableSt.registerOutParameter(14, Types.VARCHAR); 
	    callableSt.registerOutParameter(15, Types.VARCHAR);
	    
	    rs = callableSt.executeQuery();
	    returnCode = callableSt.getString(14);
        returnMessage = callableSt.getString(15);
	    
	    if(rs != null){
	    	int rowKeyid = 0;
	    	while(rs.next()){
	    		EventPartCostDVO eventCostDVO =  new EventPartCostDVO();
	        	eventCostDVO.setM_strPartNo(rs.getString(1));
	        	eventCostDVO.setM_strPartColor(rs.getString(2));
	        	eventCostDVO.setM_partName(rs.getString(3));
	        	eventCostDVO.setM_strPlantLoc(rs.getString(4));
	        	eventCostDVO.setM_nSupplierNumber(rs.getString(5));
	        	eventCostDVO.setM_strSupplierName(rs.getString(6));
	        	eventCostDVO.setM_strProcGroup(rs.getString(7));
	        	eventCostDVO.setM_strCarryExclusive(rs.getString(8));
	        	eventCostDVO.setM_strRptCurr(rs.getString(9));
	        	eventCostDVO.setM_strE2Cost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(10)));
	        	eventCostDVO.setM_strCurrMnthCstChng(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(11)));
	        	eventCostDVO.setM_strAdjustedE2Cost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(12)));
	        	eventCostDVO.setM_strMonthlyEndCost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(13)));// check in table
	        	eventCostDVO.setM_strTBACost(new DecimalFormat(ApplicationConstantsIF.APP_CONSTANTS.FOUR_DECIMAL_FORMAT).format(rs.getDouble(14))); // check in table
	        	

	        	eventCostDVO.setM_bSp506(false);
	        	eventCostDVO.setM_bSp615(false);
	        	eventCostDVO.setM_bSp617(true);
	        	
	        	eventCostDVO.setM_strItemEventCode(str_ItemCode);
	        	eventCostDVO.setM_strEventName(str_EventName);
	        	eventCostDVO.setM_bigEventRev(big_EventRev);
	        	eventCostDVO.setM_nEventPartCostRowKey(rowKeyid++);
	        	
	        	arlEventPartCostOutList.add(eventCostDVO);
	    	}
	    }
	
	}catch (SQLException e) {
		throwDatabaseException(e);
	} finally {
		cleanUp(connection, callableSt, rs, location);
    }
    listDVO.setList(arlEventPartCostOutList);
    responseDVO.setM_abstractDVO(listDVO);
    
    logger.debug("\n Exiting EventProcessingDAO.searchEventPartCost_E2CE()");
    return responseDVO;
}


public boolean updateReviewCostChangeE2CEData(RequestDVO requestDVO) throws ApplicationException{
	logger.debug("\n Entering updateReviewCostChangeE2CEData()");
	String location = CLASS_NAME + ".updateReviewCostChangeE2CEData";
	
	int m_strMPCE_status=0;
	HashMap hmpReviewCostMap = new HashMap();
    HashMapDVO hmpMapDVO = (HashMapDVO)requestDVO.getM_abstractDVO();
    hmpReviewCostMap  = hmpMapDVO.getM_hmpMap();
	EventPartCostDVO inDVO = new EventPartCostDVO();
	List<ReviewEventCostChangesDVO> m_lReviewEventCostChgList = new ArrayList<ReviewEventCostChangesDVO>();
	m_lReviewEventCostChgList = (ArrayList<ReviewEventCostChangesDVO>)hmpReviewCostMap.get(ApplicationConstantsIF.HMAP_KEY.REVIEW_COST_CHANGES_DT);
	inDVO = (EventPartCostDVO)hmpReviewCostMap.get(ApplicationConstantsIF.HMAP_KEY.SELECTED_EVENT_PART_COST_DVO);
	int counter = 0;
	boolean isSuccess = false;
	updateMCCCodeIfChanged(inDVO, m_lReviewEventCostChgList,requestDVO.getM_userInfoDVO().getM_strUserLogonId());
    final String procedureCall = replaceSchemaNames("{call --PROC_SCHEMA--.FCS712P(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
	"?, ?, ?)}");
    
    Connection connection = null;
    CallableStatement callableSt = null;
    try{
    	connection = getJdbcTemplateObject().getDataSource().getConnection();
    	callableSt = connection.prepareCall(procedureCall);
        callableSt.setString(1, inDVO.getM_strEventName());
        logger.debug("Event NAme : "+inDVO.getM_strEventName());
        callableSt.setBigDecimal(2, inDVO.getM_bigEventRev());
        logger.debug("Event Rev : "+inDVO.getM_bigEventRev());
        callableSt.setString(3, inDVO.getM_strPartNo() != null ? inDVO.getM_strPartNo() : "");
        logger.debug("Part No : "+inDVO.getM_strPartNo());
        callableSt.setString(4, inDVO.getM_strPartColor() != null ? inDVO.getM_strPartColor() : "");
        logger.debug("Part Color : "+inDVO.getM_strPartColor());
        callableSt.setString(5, inDVO.getM_nSupplierNumber() != null ? inDVO.getM_nSupplierNumber() : "");
        logger.debug("Supplier No : "+inDVO.getM_nSupplierNumber());
        callableSt.setString(6, inDVO.getM_strPlantLoc() != null ? inDVO.getM_strPlantLoc() : "");
        logger.debug("Plant Loc : "+inDVO.getM_strPlantLoc());
        callableSt.setString(7, inDVO.getM_strE2Cost() != null ? inDVO.getM_strE2Cost() : "");
        logger.debug("E2 Cost : "+inDVO.getM_strE2Cost());
        callableSt.setString(8, inDVO.getM_strE2CostInYen() != null ? inDVO.getM_strE2CostInYen() : "");
        logger.debug("E2 Cost in YEN : "+inDVO.getM_strE2CostInYen());
        
        BigDecimal nbAdjAmt = new BigDecimal(Utility.isStringNullOrEmpty(inDVO.getM_strAdjAmtReview()) ? "0" : inDVO.getM_strAdjAmtReview());
        logger.debug("Adjustment Amount : "+nbAdjAmt);
        callableSt.setBigDecimal(9, nbAdjAmt != null ? nbAdjAmt : new BigDecimal(0));
        
        nbAdjAmt = new BigDecimal(Utility.isStringNullOrEmpty(inDVO.getM_strAdjAmtReviewInYen()) ? "0" : inDVO.getM_strAdjAmtReviewInYen());
        logger.debug("Adjstment Amount In Yen : "+nbAdjAmt);
        callableSt.setBigDecimal(10, nbAdjAmt != null ? nbAdjAmt : new BigDecimal(0));
        callableSt.setString(11, inDVO.getM_strAcCommentText() != null ? inDVO.getM_strAcCommentText() : "");
        logger.debug("Adjstment Comment : "+inDVO.getM_strAcCommentText());
        
        int setterMccParam = 11;
        for(ReviewEventCostChangesDVO costChangesDVO : m_lReviewEventCostChgList){
	    	counter++;
	    		if(counter <= 29){
	    			if(inDVO.getM_nSupplierNumber().contains("JN"))
	    				callableSt.setBigDecimal(++setterMccParam, costChangesDVO.getM_bigCostChangeAmtInYen()!= null ? costChangesDVO.getM_bigCostChangeAmtInYen() : new BigDecimal(0.0000));
	    			else
	    				callableSt.setBigDecimal(++setterMccParam, costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
	    			logger.debug("\n mcc param "+setterMccParam+ " Cost change amount :"+costChangesDVO.getM_bigCostChangeAmt() != null ? costChangesDVO.getM_bigCostChangeAmt() : new BigDecimal(0.0000));
	    			callableSt.setString(++setterMccParam, costChangesDVO.getM_strCostChangeCode() != null ? costChangesDVO.getM_strCostChangeCode() : "");
	    			logger.debug("\n mcc param "+setterMccParam+ " Cost change Code :"+costChangesDVO.getM_strCostChangeCode() != null ? costChangesDVO.getM_strCostChangeCode() : "");    			
	    			callableSt.setString(++setterMccParam, costChangesDVO.getM_strComment() != null ? costChangesDVO.getM_strComment() : "");
	    			logger.debug("\n mcc param "+setterMccParam+ " Comment : "+costChangesDVO.getM_strComment() != null ? costChangesDVO.getM_strComment() : "");

	    			callableSt.setDate(++setterMccParam, (Date) ((Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) != null ? (Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) : null));
	    			logger.debug("\n mcc param "+setterMccParam+ " Actual Date : "+(Date) ((Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) != null ? (Utility.convertStringToSqlDate(costChangesDVO.getM_strActQuoteDate(), "MM/dd/yyyy")) : null));

	    			callableSt.setDate(++setterMccParam, (Date) ((Utility.convertStringToSqlDate(costChangesDVO.getM_strNewQuoteDate(), "MM/dd/yyyy")) != null ? (Utility.convertStringToSqlDate(costChangesDVO.getM_strNewQuoteDate(), "MM/dd/yyyy")) : null));
	    			logger.debug("\n mcc param "+setterMccParam+ " New Date : "+(Date) ((Utility.convertStringToSqlDate(costChangesDVO.getM_strNewQuoteDate(), "MM/dd/yyyy")) != null ? (Utility.convertStringToSqlDate(costChangesDVO.getM_strNewQuoteDate(), "MM/dd/yyyy")) : null));
	    		}else
	    			break;
    	}
        
        for (int i = counter; i < 29; i++) {
        	callableSt.setBigDecimal(++setterMccParam, new BigDecimal(0.0000));
			callableSt.setString(++setterMccParam, "");
			callableSt.setString(++setterMccParam, "");
        	callableSt.setDate(++setterMccParam, (Date)null);
        	callableSt.setDate(++setterMccParam, (Date)null);
		}
        
        callableSt.setString(157, inDVO.getM_strPartQuoteProcess() != null ? inDVO.getM_strPartQuoteProcess() : "");//PQPC
        logger.debug("\n Part Quote process : "+inDVO.getM_strPartQuoteProcess() != null ? inDVO.getM_strPartQuoteProcess() : "");
        callableSt.setString(158, inDVO.getM_strPartQuoteProcessInYen() != null ? inDVO.getM_strPartQuoteProcessInYen() : "");//PQPC In Yen
        logger.debug("\n Part Quote process in YEN: "+inDVO.getM_strPartQuoteProcessInYen() != null ? inDVO.getM_strPartQuoteProcessInYen() : "");
        
		callableSt.setString(159, inDVO.getM_strPmtCurrency() != null ? inDVO.getM_strPmtCurrency() : "");
        callableSt.setString(160, "FCS712P");//186
        callableSt.setString(161, requestDVO.getM_userInfoDVO().getM_strUserLogonId());
        callableSt.registerOutParameter(162, Types.VARCHAR);
        callableSt.registerOutParameter(163, Types.VARCHAR);
        
        m_strMPCE_status = callableSt.executeUpdate();
        String returnCode = callableSt.getString(162);
        String returnMessage = callableSt.getString(163);
        if(null != returnCode && returnCode.equalsIgnoreCase(ApplicationConstantsIF.APP_CONSTANTS.SUCCESS_RETURN_CODE)
        		&& (null == returnMessage || returnMessage.trim().isEmpty())){
        	isSuccess = true;
        } else {
        	isSuccess = false;
        }
        logger.debug("\n Status value : "+ m_strMPCE_status);
    }catch(Exception e){
    	throwDatabaseException(e);
    }
    finally {
    	cleanUp(connection, callableSt, null, location);
    }
	logger.debug("\n Exiting updateReviewCostChangeE2CEData() .. status value >> " +m_strMPCE_status);
	return isSuccess;
}

public boolean checkIfOldEvent(RequestDVO requestDVO) throws ApplicationException {
	
	boolean isOld = false;
	int rowCount = 0;
	try{
		EventPartCostDVO partCostDVO = (EventPartCostDVO) requestDVO.getM_abstractDVO();
		
		String eventName = partCostDVO.getM_strEventName();
		BigDecimal eventRev = partCostDVO.getM_bigEventRev();
		
		rowCount = getJdbcTemplateObject().queryForObject(replaceSchemaNames(CHECK_FOR_OLD_EVENTS) , new Object[]{eventName, eventRev}, Integer.class);
		isOld = rowCount > 0 ? true : false;
	}
	catch (Exception e) {
		throwDatabaseException(e);
	}
	return isOld;
}

/**
 * @return the returnCode
 */
public String getReturnCode() {
	return returnCode;
}


/**
 * @param returnCode the returnCode to set
 */
public void setReturnCode(String returnCode) {
	this.returnCode = returnCode;
}


/**
 * @return the returnMessage
 */
public String getReturnMessage() {
	return returnMessage;
}


/**
 * @param returnMessage the returnMessage to set
 */
public void setReturnMessage(String returnMessage) {
	this.returnMessage = returnMessage;
}

}

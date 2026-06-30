package com.honda.cart2.bo.eventprocessing;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.honda.cart2.common.dvo.HashMapDVO;
import com.honda.cart2.common.dvo.RequestDVO;
import com.honda.cart2.common.dvo.ResponseDVO;
import com.honda.cart2.common.exception.ApplicationException;
import com.honda.cart2.common.util.ApplicationConstantsIF;
import com.honda.cart2.dataaccess.eventprocessing.EventPartCostDVO;
import com.honda.cart2.dataaccess.eventprocessing.EventPartCostFindDVO;
import com.honda.cart2.dataaccess.eventprocessing.EventProcessingDAO;
import com.honda.cart2.dataaccess.eventprocessing.EventProdVolDVO;
import com.honda.cart2.dataaccess.eventprocessing.EventProdVolFindDVO;


@Component
public class EventProcessingBO {
	private String CLASS_NAME = EventProcessingBO.class.getName();
	
	@Autowired
	EventProcessingDAO eventProcessingDAO ;
	/**
	 * 
	 */
	public EventProcessingBO() {
		// TODO Auto-generated constructor stub
	}
	
	public ResponseDVO populateDropDown() throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventProcessingDAO.populateDropDown();
		return responseDVO;
	}
	
	
	public ResponseDVO getAdjAmtLoadDt (RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		
		String str_CmsItemCode = null;
		EventPartCostDVO adjAmtLdDtDVO = (EventPartCostDVO)requestDVO.getM_abstractDVO();
			str_CmsItemCode  = adjAmtLdDtDVO.getM_strItemEventCode();
		if(str_CmsItemCode.equals("MPCE") || str_CmsItemCode.equals("NMCE")){
			responseDVO = eventProcessingDAO.getAdjAmtLoadDt_MPCE(requestDVO);
		}
		if(str_CmsItemCode.equals("E2CE")){
			responseDVO = eventProcessingDAO.getAdjAmtLoadDt_E2CE(requestDVO);
		}
		return responseDVO;
	}
	
	
	public boolean updateReviewCostChangesData(RequestDVO requestDVO) throws ApplicationException{
		
		HashMap hmpReviewCostMap = new HashMap();
	    HashMapDVO hmpMapDVO = (HashMapDVO)requestDVO.getM_abstractDVO();
	    hmpReviewCostMap  = hmpMapDVO.getM_hmpMap();
		EventPartCostDVO eventPartCostDVO = new EventPartCostDVO();
		Map<String,EventProdVolDVO> hmpSelectedAssetDetails = new HashMap<String, EventProdVolDVO>();
	    eventPartCostDVO = (EventPartCostDVO)hmpReviewCostMap.get(ApplicationConstantsIF.HMAP_KEY.SELECTED_EVENT_PART_COST_DVO);
		
		boolean status=false;
		String str_CmsItemCode = eventPartCostDVO.getM_strItemEventCode();
		if(str_CmsItemCode.equals("MPCE") || str_CmsItemCode.equals("NMCE")){
			status = eventProcessingDAO.updateReviewCostChangeMPCEData(requestDVO);
		}
		if(str_CmsItemCode.equals("BUCE")){
			status = eventProcessingDAO.updateReviewCostChangeBUCEData(requestDVO);
		}
		if(str_CmsItemCode.equals("E2CE")){
			status = eventProcessingDAO.updateReviewCostChangeE2CEData(requestDVO);
		}
		return status;
	}
	
	public int updateEventPartCostData(RequestDVO requestDVO) throws ApplicationException{
		int status=0;
		String str_CmsItemCode = null;
		
		HashMap hmpEventPartCostMap = new HashMap();
	    HashMapDVO hmpMapDVO = (HashMapDVO)requestDVO.getM_abstractDVO();
	    hmpEventPartCostMap  = hmpMapDVO.getM_hmpMap();
		EventPartCostDVO partCostList = new EventPartCostDVO();
		
			str_CmsItemCode  = (String)hmpEventPartCostMap.get(ApplicationConstantsIF.HMAP_KEY.EVENT_PART_COST_ITEMCODE);
		if(str_CmsItemCode.equals("BUCE")){
			status = eventProcessingDAO.updateEventPartCostBUCEData(requestDVO);
			
		}
		
		return status;
	}
	
	
	
	/*
	 * This method returns the datagrid based on the CMS_ITEM_CODE MPCE or BUCE or NMCE
	 * If MPCE then DAO's searchEventPartCost_MPCE() is called
	 * If BUCE then DAO's searchEventPartCost_BUCE() is called
	 */
	public ResponseDVO searchEventPartCost(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		EventPartCostFindDVO eventPartCostFindDVO = (EventPartCostFindDVO)requestDVO.getM_abstractDVO();
		String str_CmsItemCode = eventPartCostFindDVO.getM_strCmsItemCode();
		// Check for PH_CMS_ITEM_CODE MPCE
		if(str_CmsItemCode.trim().equals("MPCE") || str_CmsItemCode.trim().equals("NMCE")){
		
			if(eventPartCostFindDVO.getM_strPartNo() == null){
				eventPartCostFindDVO.setM_strPartNo("");
			}
			if(eventPartCostFindDVO.getM_strPartColor() == null){
				 eventPartCostFindDVO.setM_strPartColor("");
			}
		    if(eventPartCostFindDVO.getM_SupplierNumber() == null){
		    	eventPartCostFindDVO.setM_SupplierNumber("");
		    }
		    if(eventPartCostFindDVO.getM_strPartStageCode() == null){
		    	eventPartCostFindDVO.setM_strPartStageCode("");
		    }
		    if(eventPartCostFindDVO.getM_strPlantLoc() == null){
		    	eventPartCostFindDVO.setM_strPlantLoc("");
		    }
		    if(eventPartCostFindDVO.getM_strPaymentCurrency() == null){
		    	eventPartCostFindDVO.setM_strPaymentCurrency("");
		    }
		    if(eventPartCostFindDVO.getM_strProcGroup() == null){
		    	eventPartCostFindDVO.setM_strProcGroup("");
		    }
		    if(eventPartCostFindDVO.getM_strDesignSect() == null){
		    	eventPartCostFindDVO.setM_strDesignSect("");
		    }
			if(eventPartCostFindDVO.getM_strCarryExclusive() == null){
				eventPartCostFindDVO.setM_strCarryExclusive("");
			}
			if(eventPartCostFindDVO.getM_strCostCategory() == null){
				eventPartCostFindDVO.setM_strCostCategory("");
			}
			
			requestDVO.setM_abstractDVO(eventPartCostFindDVO);
			responseDVO = eventProcessingDAO.searchEventPartCost_MPCE(requestDVO);
		}
		// Check for PH_CMS_ITEM_CODE BUCE
		if(str_CmsItemCode.trim().equals("BUCE")){
			
			if(eventPartCostFindDVO.getM_strPartNo() == null){
				eventPartCostFindDVO.setM_strPartNo("");
			}
			if(eventPartCostFindDVO.getM_strPartColor() == null){
				 eventPartCostFindDVO.setM_strPartColor("");
			}
		    if(eventPartCostFindDVO.getM_SupplierNumber() == null){
		    	eventPartCostFindDVO.setM_SupplierNumber("");
		    }
		    if(eventPartCostFindDVO.getM_strPartStageCode() == null){
		    	eventPartCostFindDVO.setM_strPartStageCode("");
		    }
		    if(eventPartCostFindDVO.getM_strPlantLoc() == null){
		    	eventPartCostFindDVO.setM_strPlantLoc("");
		    }
		    if(eventPartCostFindDVO.getM_strPaymentCurrency() == null){
		    	eventPartCostFindDVO.setM_strPaymentCurrency("");
		    }
		    if(eventPartCostFindDVO.getM_strProcGroup() == null){
		    	eventPartCostFindDVO.setM_strProcGroup("");
		    }
		    if(eventPartCostFindDVO.getM_strDesignSect() == null){
		    	eventPartCostFindDVO.setM_strDesignSect("");
		    }
			if(eventPartCostFindDVO.getM_strCarryExclusive() == null){
				eventPartCostFindDVO.setM_strCarryExclusive("");
			}
			if(eventPartCostFindDVO.getM_strCostCategory() == null){
				eventPartCostFindDVO.setM_strCostCategory("");
			}
			
			requestDVO.setM_abstractDVO(eventPartCostFindDVO);
			responseDVO = eventProcessingDAO.searchEventPartCost_BUCE(requestDVO);
		}
		
		// Check for PH_CMS_ITEM_CODE E2CE
		if("E2CE".equals(str_CmsItemCode.trim())){
			if(eventPartCostFindDVO.getM_strPartNo() == null){
				eventPartCostFindDVO.setM_strPartNo("");
			}
			if(eventPartCostFindDVO.getM_strPartColor() == null){
				 eventPartCostFindDVO.setM_strPartColor("");
			}
		    if(eventPartCostFindDVO.getM_SupplierNumber() == null){
		    	eventPartCostFindDVO.setM_SupplierNumber("");
		    }
		    if(eventPartCostFindDVO.getM_strPartStageCode() == null){
		    	eventPartCostFindDVO.setM_strPartStageCode("");
		    }
		    if(eventPartCostFindDVO.getM_strPlantLoc() == null){
		    	eventPartCostFindDVO.setM_strPlantLoc("");
		    }
		    if(eventPartCostFindDVO.getM_strPaymentCurrency() == null){
		    	eventPartCostFindDVO.setM_strPaymentCurrency("");
		    }
		    if(eventPartCostFindDVO.getM_strProcGroup() == null){
		    	eventPartCostFindDVO.setM_strProcGroup("");
		    }
		    if(eventPartCostFindDVO.getM_strDesignSect() == null){
		    	eventPartCostFindDVO.setM_strDesignSect("");
		    }
			if(eventPartCostFindDVO.getM_strCarryExclusive() == null){
				eventPartCostFindDVO.setM_strCarryExclusive("");
			}
			if(eventPartCostFindDVO.getM_strCostCategory() == null){
				eventPartCostFindDVO.setM_strCostCategory("");
			}
			
			requestDVO.setM_abstractDVO(eventPartCostFindDVO);
			responseDVO = eventProcessingDAO.searchEventPartCost_E2CE(requestDVO);
		}
		
		return responseDVO;
	}
	/*
	 * Method is called when Find Now button is clicked from Event Production Volume search page
	 */
	public ResponseDVO getEventProdVolCostGrid(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		EventProdVolFindDVO eventProdVolFindDVO = (EventProdVolFindDVO)requestDVO.getM_abstractDVO();
		
		
		if(eventProdVolFindDVO.getM_strPlantLoc() != null){
			eventProdVolFindDVO.setM_strPlantLoc(eventProdVolFindDVO.getM_strPlantLoc());
	    }
		else{
			eventProdVolFindDVO.setM_strPlantLoc("");
		}
		if(eventProdVolFindDVO.getM_strModel() == null){
			eventProdVolFindDVO.setM_strModel("");
		}
		if(eventProdVolFindDVO.getM_strType() == null){
			eventProdVolFindDVO.setM_strType("");
		}
		if(eventProdVolFindDVO.getM_strOption() == null){
			eventProdVolFindDVO.setM_strOption("");
		}
		
		responseDVO = eventProcessingDAO.getEventProdVolCostGrid(requestDVO);
		return responseDVO;
	}
	
	
	public ResponseDVO findEventPartList(RequestDVO requestDVO) throws ApplicationException{
		// handle transaction
		// call DAO layer
		ResponseDVO responseDVO = null;
		responseDVO = eventProcessingDAO.findEventPartList(requestDVO);
		return responseDVO;
	}
	
	public ResponseDVO getCostChangesGrid(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		EventPartCostDVO eventPartCostDVO = (EventPartCostDVO)requestDVO.getM_abstractDVO();
		if(eventPartCostDVO.getM_strPartNo() == null){
			eventPartCostDVO.setM_strPartNo("");
		}
		if(eventPartCostDVO.getM_strPartColor() == null){
			eventPartCostDVO.setM_strPartColor("");
		}
		if(eventPartCostDVO.getM_strPlantLoc() == null){
			eventPartCostDVO.setM_strPlantLoc("");
	    }
	    if(eventPartCostDVO.getM_nSupplierNumber() == null){
	    	eventPartCostDVO.setM_nSupplierNumber("");
	    }
	    responseDVO = eventProcessingDAO.getCostChangesGrid(requestDVO);
		return responseDVO;
	}
	
	public ResponseDVO getPurchaseCostChangesGrid(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		EventPartCostDVO eventPartCostDVO = (EventPartCostDVO)requestDVO.getM_abstractDVO();
		if(eventPartCostDVO.getM_strPartNo() == null){
			eventPartCostDVO.setM_strPartNo("");
		}
		if(eventPartCostDVO.getM_strPartColor() == null){
			eventPartCostDVO.setM_strPartColor("");
		}
		if(eventPartCostDVO.getM_strPlantLoc() == null){
			eventPartCostDVO.setM_strPlantLoc("");
	    }
	    if(eventPartCostDVO.getM_nSupplierNumber() == null){
	    	eventPartCostDVO.setM_nSupplierNumber("");
	    }
	    responseDVO = eventProcessingDAO.getPurchaseCostChangesGrid(requestDVO);
		return responseDVO;
	}
	
	public int updateEventProdVolCost(RequestDVO requestDVO) throws ApplicationException{
		int status = eventProcessingDAO.updateEventProdVolCost(requestDVO);
		return status;
	}
	
	public ResponseDVO searchFocusCodes(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventProcessingDAO.searchFocusCodes(requestDVO);
		return responseDVO;
	}
	
	public ResponseDVO searchCstGrp(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventProcessingDAO.searchCstGrp(requestDVO);
		return responseDVO;
	}
	
	public void insertGenGrpCst(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		eventProcessingDAO.insertGenGrpCst(requestDVO);
	}
	
	public void insertFocusCodes(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		eventProcessingDAO.insertUpdateFocusCodes(requestDVO);
	}
	
	public ResponseDVO deleteFocusCodes(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		eventProcessingDAO.deleteFocusCodes(requestDVO);
		return responseDVO;
	}
	
	public void deleteGrpCst(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		eventProcessingDAO.deleteGrpCst(requestDVO);
	}
	
	
	public void updateFocusCodes(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		eventProcessingDAO.updateFocusCodes(requestDVO);
	}
	
	public void applyFocusCodes(RequestDVO requestDVO) throws ApplicationException{
		eventProcessingDAO.insertUpdateFocusCodes(requestDVO);
	}
	
	public ResponseDVO addNewEventPart(RequestDVO requestDVO) throws ApplicationException{
		// handle transaction
		// call DAO layer
		ResponseDVO responseDVO = null;
		
		responseDVO = eventProcessingDAO.addNewEventPart(requestDVO);
		return responseDVO;
	}
	
	public boolean updateEventPart(RequestDVO requestDVO) throws ApplicationException{
		// handle transaction
		// call DAO layer
		return eventProcessingDAO.updateEventPart(requestDVO);
	}
	
	public boolean deleteEventPart(RequestDVO requestDVO) throws ApplicationException{
		// handle transaction
		// call DAO layer
		return eventProcessingDAO.deleteEventPart(requestDVO);
	}
	
	public ResponseDVO getEventPartDetails(RequestDVO requestDVO) throws ApplicationException{
		// handle transaction
		ResponseDVO responseDVO = null;
		responseDVO = eventProcessingDAO.getEventPartDetails(requestDVO);
		return responseDVO;
	}
	
	public int importFileData(RequestDVO requestDVO) throws ApplicationException{
		 int impStatus = eventProcessingDAO.importFileData(requestDVO);
		 return impStatus;
	}
	

	public ResponseDVO getEventSecurityCode(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventProcessingDAO.getEventSecurityCode(requestDVO);
		return responseDVO;
	}

	public String[] validateActEventIsAttachedToBudget(RequestDVO requestDVO) throws ApplicationException {
		return eventProcessingDAO.validateActEventIsAttachedToBudget(requestDVO);
	}
	
	public String eventFreezeCheck(String eventName, Integer revNo) throws ApplicationException {
		return eventProcessingDAO.eventFreezeCheck(eventName, revNo);
	}
	
	public String getQuoteNumber(RequestDVO requestDVO) throws ApplicationException {
		return eventProcessingDAO.getQuoteNumber(requestDVO);
	}
	
	public String getQuoteComment(String quoteNo) throws ApplicationException {
		return eventProcessingDAO.getQuoteComments(quoteNo);
	}
	
	public boolean applyCostChangesToAttachedBudgetEvt(RequestDVO requestDVO) throws ApplicationException{
		return eventProcessingDAO.applyCostChangesToAttachedBudgetEvt(requestDVO);
	}
	
	public Object[] getExchangeRatesJPY(RequestDVO requestDVO) throws ApplicationException {
		
		EventPartCostDVO adjAmtLdDtDVO = (EventPartCostDVO)requestDVO.getM_abstractDVO();
		String str_CmsItemCode  = adjAmtLdDtDVO.getM_strItemEventCode();
		Object[] rates = null;
		
		if("MPCE".equals(str_CmsItemCode) || "NMCE".equals(str_CmsItemCode)){
			rates = eventProcessingDAO.getExchangeRatesJPY_MPC(requestDVO);
		}
		if("E2CE".equals(str_CmsItemCode) || "BUCE".equals(str_CmsItemCode)){
			rates = eventProcessingDAO.getExchangeRatesJPY(requestDVO);
		}
		return rates;
	}
	
	public boolean checkIfOldEvent(RequestDVO requestDVO) throws ApplicationException {
		return eventProcessingDAO.checkIfOldEvent(requestDVO);
	}
}

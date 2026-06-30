package com.honda.cart2.bo.eventprocessing;

import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.honda.cart2.common.dvo.HashMapDVO;
import com.honda.cart2.common.dvo.PartLookupDVO;
import com.honda.cart2.common.dvo.RequestDVO;
import com.honda.cart2.common.dvo.ResponseDVO;
import com.honda.cart2.common.dvo.SupplierLookupDVO;
import com.honda.cart2.common.exception.ApplicationException;
import com.honda.cart2.common.util.ApplicationConstantsIF;
import com.honda.cart2.dataaccess.eventprocessing.EventPartDAO;

/**
 * @author VCC49890
 *
 */
@Component
public class EventPartBO {
	private String CLASS_NAME = EventPartBO.class.getName();
	
	@Autowired
	EventPartDAO eventPartDAO ;
	/**
	 * 
	 */
	public EventPartBO() {
		// TODO Auto-generated constructor stub
	}
	
	public ResponseDVO findEventPartList(RequestDVO requestDVO) throws ApplicationException{
		// handle transaction
		// call DAO layer
		ResponseDVO responseDVO = null;
		responseDVO = eventPartDAO.findEventPartList(requestDVO);
		return responseDVO;
	}
	
	public ResponseDVO updateEventPartList(RequestDVO requestDVO) throws ApplicationException{
		// handle transaction
		// call DAO layer
		return eventPartDAO.updateEventPartList(requestDVO);
	}
	
	public ResponseDVO deleteEventPart(RequestDVO requestDVO) throws ApplicationException{
		// handle transaction
		// call DAO layer
		return eventPartDAO.deleteEventPart(requestDVO);
	}
	
	public ResponseDVO fetchEventPartDetails(RequestDVO requestDVO) throws ApplicationException{
		// handle transaction
		return eventPartDAO.fetchEventPartDetails(requestDVO);
	}

	public ResponseDVO updateEventApplication(RequestDVO requestDVO) throws ApplicationException{
		return eventPartDAO.updateEventApplication(requestDVO);
	}
	public String validateEventIsActualOrBudget(RequestDVO requestDVO) throws ApplicationException{
		return eventPartDAO.validateEventIsActualOrBudget(requestDVO);
	}
	public String[] validateActEventIsAttachedToBudget(RequestDVO requestDVO) throws ApplicationException{
		return eventPartDAO.validateActEventIsAttachedToBudget(requestDVO);
	}
	public String validatePriorBudgetEventFreezCheck(RequestDVO requestDVO,String[] priorBudgetEventAndRev) throws ApplicationException{
		return eventPartDAO.validatePriorBudgetEventFreezCheck(requestDVO,priorBudgetEventAndRev);
	}

	public ResponseDVO addUpdateEventPart(RequestDVO requestDVO) throws ApplicationException{
		Boolean isAdd = null;
		HashMap hmap = new HashMap();
		HashMapDVO hmapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
		hmap = hmapDVO.getM_hmpMap();
		isAdd = (Boolean) hmap.get(ApplicationConstantsIF.HMAP_KEY.IS_ADD);
		if(isAdd)
			return eventPartDAO.addEventPart(requestDVO);
		else
			return eventPartDAO.updateEventPart(requestDVO);
	}

	public ResponseDVO updatePartCostList(RequestDVO requestDVO) throws ApplicationException{
		return eventPartDAO.updatePartCostList(requestDVO);
	}

	public String getEventNewPart(String partNo) throws ApplicationException{
		return eventPartDAO.getEventNewPart(partNo);
	}

	public String getPart(String partNo) throws ApplicationException{
		return eventPartDAO.getPart(partNo);
	}

	public String getFieldLevelSecurityValue(RequestDVO requestDVO) throws ApplicationException{
		return eventPartDAO.getFieldLevelSecurityValue(requestDVO);
	}

	public ResponseDVO getSelectedPartDetails(RequestDVO requestDVO) throws ApplicationException{
		return eventPartDAO.getSelectedPartDetails(requestDVO);
	}

	public boolean validateEventPartSupplier(String eventName, int revNum,
			String partNumber, String partColor, String supplierNo) throws ApplicationException {
		return eventPartDAO.validateEventPartSupplier(eventName , revNum , partNumber , partColor , supplierNo);
	}

	public ResponseDVO copyEventPart(RequestDVO requestDVO) throws ApplicationException{
		return eventPartDAO.copyEventPart(requestDVO);
	}

	public ResponseDVO findParts(RequestDVO requestDVO) throws ApplicationException{
		PartLookupDVO partLookup = new PartLookupDVO();
		partLookup = (PartLookupDVO) requestDVO.getM_abstractDVO();
		if(null != partLookup && null != partLookup.getM_strType() && "SEARCH".equalsIgnoreCase(partLookup.getM_strType()) )
			return eventPartDAO.findEventParts(requestDVO);
		else
			return eventPartDAO.findParts(requestDVO);
	}

	public ResponseDVO findSuppliers(RequestDVO requestDVO) throws ApplicationException{
		SupplierLookupDVO suppLookup = new SupplierLookupDVO();
		suppLookup = (SupplierLookupDVO) requestDVO.getM_abstractDVO();
		if(null != suppLookup && null != suppLookup.getM_strType() && "SEARCH".equalsIgnoreCase(suppLookup.getM_strType()) )
			return eventPartDAO.findEventSuppliers(requestDVO);
		else
			return eventPartDAO.findSuppliers(requestDVO);
	}

	public boolean createNewPart(RequestDVO requestDVO) throws ApplicationException{
		return eventPartDAO.createNewPart(requestDVO);
	}

	public ResponseDVO freezeCheck(RequestDVO requestDVO) throws ApplicationException{
		return eventPartDAO.freezeCheck(requestDVO);
	}
}

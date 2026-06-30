package com.honda.cart2.service.eventprocessing;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.honda.cart2.bo.eventprocessing.EventPartBO;
import com.honda.cart2.common.dvo.RequestDVO;
import com.honda.cart2.common.dvo.ResponseDVO;
import com.honda.cart2.common.exception.ApplicationException;
import com.honda.cart2.common.service.CommonService;

/**
 * @author VCC49890
 *
 */
@Service
public class EventPartService extends CommonService{
	
	@Autowired
	// inject BO class object
	EventPartBO eventPartBO;
	
	public EventPartService() {
	}
	
	
	public ResponseDVO findEventPartList(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventPartBO.findEventPartList(requestDVO);
		return responseDVO;
	}
	
	
	public ResponseDVO updateEventPartList(RequestDVO requestDVO) throws ApplicationException{
		return eventPartBO.updateEventPartList(requestDVO);
	}
	
	public ResponseDVO deleteEventPart(RequestDVO requestDVO) throws ApplicationException{
		return eventPartBO.deleteEventPart(requestDVO);
	}
	
	public ResponseDVO fetchEventPartDetails(RequestDVO requestDVO) throws ApplicationException{
		return eventPartBO.fetchEventPartDetails(requestDVO);
	}


	public ResponseDVO updateEventApplication(RequestDVO requestDVO) throws ApplicationException{
		return eventPartBO.updateEventApplication(requestDVO);
	}
		
	public String validateEventIsActualOrBudget(RequestDVO requestDVO) throws ApplicationException{
		return eventPartBO.validateEventIsActualOrBudget(requestDVO);
	}
	
	public String[] validateActEventIsAttachedToBudget(RequestDVO requestDVO) throws ApplicationException{
		return eventPartBO.validateActEventIsAttachedToBudget(requestDVO);
	}
	
	public String validatePriorBudgetEventFreezCheck(RequestDVO requestDVO,String[] priorBudgetEventAndRev) throws ApplicationException{
		return eventPartBO.validatePriorBudgetEventFreezCheck(requestDVO,priorBudgetEventAndRev);
	}


	public ResponseDVO addUpdateEventPart(RequestDVO requestDVO)  throws ApplicationException{
		return eventPartBO.addUpdateEventPart(requestDVO);
	}


	public ResponseDVO updatePartCostList(RequestDVO requestDVO) throws ApplicationException{
		return eventPartBO.updatePartCostList(requestDVO);
	}



	public String getEventNewPart(String partNo) throws ApplicationException{
		return eventPartBO.getEventNewPart(partNo);
	}


	public String getPart(String partNo) throws ApplicationException{
		return eventPartBO.getPart(partNo);
	}


	public String getFieldLevelSecurityValue(RequestDVO requestDVO) throws ApplicationException{
		return eventPartBO.getFieldLevelSecurityValue(requestDVO);
	}


	public ResponseDVO getSelectedPartDetails(RequestDVO requestDVO) throws ApplicationException {
		return eventPartBO.getSelectedPartDetails(requestDVO);
	}


	public boolean validateEventPartSupplier(String eventName, int revNum,
			String partNumber, String partColor, String supplierNo) throws ApplicationException{
		return eventPartBO.validateEventPartSupplier(eventName , revNum , partNumber , partColor , supplierNo);
	}


	public ResponseDVO copyEventPart(RequestDVO requestDVO) throws ApplicationException{
		return eventPartBO.copyEventPart(requestDVO);
	}


	public ResponseDVO findParts(RequestDVO requestDVO) throws ApplicationException{
		return eventPartBO.findParts(requestDVO);
	}


	public ResponseDVO findSuppliers(RequestDVO requestDVO) throws ApplicationException {
		return eventPartBO.findSuppliers(requestDVO);
	}


	public boolean createNewPart(RequestDVO requestDVO) throws ApplicationException{
		return eventPartBO.createNewPart(requestDVO);
	}
	
	public ResponseDVO freezeCheck(RequestDVO requestDVO) throws ApplicationException {
		return eventPartBO.freezeCheck(requestDVO);
	}
}

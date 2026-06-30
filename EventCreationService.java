/**
 * 
 */
package com.honda.cart2.service.eventcreation;

import java.io.Serializable;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.honda.cart2.bo.eventcreation.EventCreationBO;
import com.honda.cart2.common.dvo.RequestDVO;
import com.honda.cart2.common.dvo.ResponseDVO;
import com.honda.cart2.common.exception.ApplicationException;
import com.honda.cart2.common.service.CommonService;
import com.honda.cart2.dataaccess.eventcreation.SourceDVO;

/**
 * @author vcc88135
 *Class is primarily used for call delegation and 
 *handling user defined exceptions
 */
@Service
public class EventCreationService extends CommonService implements Serializable{
	
	@Autowired
	// inject BO class object
	EventCreationBO createEventBO;

	/**
	 * 
	 */
	public EventCreationService() {
		// TODO Auto-generated constructor stub
	}
	public ResponseDVO populateDropDown() throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.populateDropDown();
		return responseDVO;
	}
	
	
	
	public void deleteEvent(RequestDVO requestDVO) throws ApplicationException{
		
		createEventBO.deleteEvent(requestDVO);
	}
	
	public ResponseDVO populateCommonList(RequestDVO requestDVO) throws ApplicationException{
		
		return null;
	}
	
	/**
	 * This method is used for searching Event Stages
	 * @param requestDVO
	 * @return
	 */
	public ResponseDVO searchEventStages(RequestDVO requestDVO)  throws ApplicationException{
		
		return createEventBO.searchEventStages(requestDVO);
	}
	
	public void addEventStage(RequestDVO requestDVO)  throws ApplicationException{

		createEventBO.addEventStage(requestDVO);
	}
	
	public void updateEventStage(RequestDVO requestDVO)  throws ApplicationException{

		createEventBO.updateEventStage(requestDVO);
		
	}
	public void deleteEventStage(RequestDVO requestDVO)  throws ApplicationException{
		
		createEventBO.deleteEventStage(requestDVO);
	}
	
	public ResponseDVO getSourceDetails(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.getSourceDetails(requestDVO);
		return responseDVO;
	}

	public ResponseDVO getSelectedRequestedApplicationDetails(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.getSelectedRequestedApplicationDetails(requestDVO);
		return responseDVO;
	}

	public ResponseDVO deleteSelectedApplications(RequestDVO requestDVO, boolean isloaded) throws ApplicationException{
		ResponseDVO responseDVO = createEventBO.deleteSelectedApplications(requestDVO,isloaded);
		return responseDVO;
	}
	public ResponseDVO getEventStatusList(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.getEventStatusList(requestDVO);
		return responseDVO;
	}
	public ResponseDVO getGetApplicationList(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.getGetApplicationList(requestDVO);
		return responseDVO;
	}
	public boolean saveDataEntryDetails(RequestDVO requestDVO) throws ApplicationException{
		// TODO Auto-generated method stub
		return createEventBO.saveDataEntryDetails(requestDVO);
	}
	public ResponseDVO getFrameEngineMissionDetails(RequestDVO requestDVO) throws ApplicationException{
		return createEventBO.getFrameEngineMissionList(requestDVO);
	}
	public ResponseDVO getExchangeRatesDetails(RequestDVO requestDVO) throws ApplicationException{
		return createEventBO.getExchangeRatesList(requestDVO);
	}
	public ResponseDVO getEventSecurityDetails(RequestDVO requestDVO) throws ApplicationException{
		return createEventBO.getEventSecurityList(requestDVO);
	}
	public boolean saveExchangeRate(RequestDVO requestDVO) throws ApplicationException{
		return createEventBO.saveExchangeRate(requestDVO);
	}
	public boolean deleteFrameEnginMissionLink(RequestDVO requestDVO) throws ApplicationException{
		return createEventBO.deleteFrameEnginMissionLink(requestDVO);
	}
	public boolean saveFEMLink(RequestDVO requestDVO) throws ApplicationException{
		return createEventBO.saveFEMLink(requestDVO);
	}
	
	public ResponseDVO searchESSBaseModels(RequestDVO requestDVO)  throws ApplicationException{
		
		return createEventBO.searchESSBaseModels(requestDVO);
	}
	public void addESSBaseModel(RequestDVO requestDVO)  throws ApplicationException{

		createEventBO.addESSBaseModel(requestDVO);
	}
	public void deleteESSBaseModel(RequestDVO requestDVO)  throws ApplicationException{

		createEventBO.deleteESSBaseModel(requestDVO);
	}

	public void deleteEventActivity(RequestDVO requestDVO)  throws ApplicationException{

		createEventBO.deleteEventActivity(requestDVO);
	}
	public void updateRawMaterialSupplier(RequestDVO requestDVO)  throws ApplicationException{

		createEventBO.updateRawMaterialSupplier(requestDVO);
	}


	public ResponseDVO addPartSource(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.addPartSource(requestDVO);
		return responseDVO;
	}
	public ResponseDVO addCostSource(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.addCostSource(requestDVO);
		return responseDVO;
	}
	
	public ResponseDVO addCostSourceBudgetEvent(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.addCostSourceBudgetEvent(requestDVO);
		return responseDVO;
	}
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * This method saves the selected Event and fetches the selected events.
	 * @param requestDVO
	 * @return
	 * @throws ApplicationException
	 */
	public ResponseDVO addCostSourceNewModel(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.addCostSourceNewModel(requestDVO);
		return responseDVO;
	}
	public ResponseDVO addInvestmentSource(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.addInvestmentSource(requestDVO);
		return responseDVO;
	}
	public void deleteSource(RequestDVO requestDVO) throws ApplicationException{
		createEventBO.deleteSource(requestDVO);
	}
	public void deleteCostSourceNewModel(RequestDVO requestDVO) throws ApplicationException{
		createEventBO.deleteCostSourceNewModel(requestDVO);
	}
	public List<SourceDVO> getSelectedCostSourceNewModelEventList(RequestDVO requestDVO) throws ApplicationException{
		return createEventBO.getSelectedCostSourceNewModelEventList(requestDVO);
	}
	public ResponseDVO getHighestRevision(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.getHighestRevision(requestDVO);
		return responseDVO;
	}
	public void addEditApplicationDetails(RequestDVO requestDVO) throws ApplicationException{
		createEventBO.addEditApplicationDetails(requestDVO);
	}
	public List<SourceDVO> getSelectedCostSourceActToBudEventList(RequestDVO requestDVO) throws ApplicationException{
		return createEventBO.getSelectedCostSourceActToBudEventList(requestDVO);
	}
	
	public void addApplications(RequestDVO requestDVO) throws ApplicationException{
		createEventBO.addApplications(requestDVO);
	}
	public ResponseDVO addAllApplications(RequestDVO requestDVO) throws ApplicationException{
		return createEventBO.addAllApplications(requestDVO);
	}
	


	public ResponseDVO searchMTODetails(RequestDVO requestDVO) throws ApplicationException {
		return createEventBO.searchMTODetails(requestDVO);
	}
	
	public void createUpdateEvent(RequestDVO requestDVO) throws ApplicationException{

		createEventBO.createUpdateEvent(requestDVO);
	}
	public ResponseDVO getEventDetails(RequestDVO requestDVO) throws ApplicationException{
		return createEventBO.getEventDetails(requestDVO);
		}
	public ResponseDVO getCostChangeReasonList(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.getCostChangeReasonList(requestDVO);
		return responseDVO;
	}
	public ResponseDVO modifyCostChangeReason(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.modifyCostChangeReason(requestDVO);
		return responseDVO;
	}
	public boolean checkIfEventAvailable(RequestDVO requestDVO) throws ApplicationException{
		boolean bAvailableFlag;
		bAvailableFlag = createEventBO.checkIfEventAvailable(requestDVO);
		return bAvailableFlag;
	}
	public boolean checkIfCostChangeReasonAvailable(RequestDVO requestDVO) throws ApplicationException{
		boolean bAvailableFlag;
		bAvailableFlag = createEventBO.checkIfCostChangeReasonAvailable(requestDVO);
		return bAvailableFlag;
	}
	public ResponseDVO deleteCostChanges(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.deleteCostChanges(requestDVO);
		return responseDVO;
	}
	public ResponseDVO getEventSecurityCode(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.getEventSecurityCode(requestDVO);
		return responseDVO;
	}
	
	public ResponseDVO getNewModelEventListForE2a(RequestDVO requestDVO) throws ApplicationException {
		ResponseDVO responseDVO = createEventBO.getNewModelEventListForE2a(requestDVO);
		return responseDVO;
	}
	
	public ResponseDVO getActualEventListForE2a(RequestDVO requestDVO) throws ApplicationException {
		ResponseDVO responseDVO = createEventBO.getActualEventListForE2a(requestDVO);
		return responseDVO;
	}
	
	public ResponseDVO createUpdateE2aEvent(RequestDVO requestDVO) throws ApplicationException {
		ResponseDVO responseDVO = createEventBO.createUpdateE2aEvent(requestDVO);
		return responseDVO;
	}
	
	public ResponseDVO getE2aEventDetails(RequestDVO requestDVO)  throws ApplicationException{
		ResponseDVO responseDVO = createEventBO.getE2aEventDetails(requestDVO);
		return responseDVO;
	}
	
	public ResponseDVO viewCopyBOMList(RequestDVO requestDVO) throws ApplicationException{
		
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.viewCopyBOMList(requestDVO);
		return responseDVO;
	}

	public ResponseDVO getProdVolumeApplicationList(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.getProdVolumeApplicationList(requestDVO);
		return responseDVO;
	}
	
	public String compareEventEndDateDailyCostLoadDate(RequestDVO requestDVO) throws ApplicationException{
		return createEventBO.compareEventEndDateDailyCostLoadDate(requestDVO);
	}
	
	public String fetchEventLoadDate(RequestDVO requestDVO) throws ApplicationException{
		return createEventBO.fetchEventLoadDate(requestDVO);
	}
	
	public ResponseDVO addPartCostSourceForIPS(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = createEventBO.addPartCostSourceForIPS(requestDVO);
		return responseDVO;
	}
	
	public String populateDailyCostLoadDate(String eventName, int revNo) throws ApplicationException{
		return createEventBO.populateDailyCostLoadDate(eventName,revNo);
	}
	
	public boolean createBIMEvent(RequestDVO requestDVO) throws ApplicationException{
		// TODO Auto-generated method stub
		return createEventBO.createBIMEvent(requestDVO);
	}
	
	public boolean validateBIMEventName(String eventName) throws ApplicationException{
		// TODO Auto-generated method stub
		return createEventBO.validateBIMEventName(eventName);
	}
}

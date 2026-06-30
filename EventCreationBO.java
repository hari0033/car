/**
 * 
 */
package com.honda.cart2.bo.eventcreation;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager; import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.honda.cart2.common.dvo.HashMapDVO;
import com.honda.cart2.common.dvo.ListDVO;
import com.honda.cart2.common.dvo.RequestDVO;
import com.honda.cart2.common.dvo.ResponseDVO;
import com.honda.cart2.common.dvo.UserInfoDVO;
import com.honda.cart2.common.exception.ApplicationException;
import com.honda.cart2.common.exception.ExceptionMessage;
import com.honda.cart2.common.exception.ExceptionType;
import com.honda.cart2.common.util.ApplicationConstantsIF;
import com.honda.cart2.dataaccess.eventcreation.EventCreationDAO;
import com.honda.cart2.dataaccess.eventcreation.EventDVO;
import com.honda.cart2.dataaccess.eventcreation.RequestedApplicationDVO;
import com.honda.cart2.dataaccess.eventcreation.SourceDVO;

/**
 * @author vcc88135
 *Class is primarily responsible for handling business validations
 *and business logic
 */
@Component
public class EventCreationBO implements Serializable{

	@Autowired
	EventCreationDAO eventCreationDAO;
	private static Logger logger = LogManager.getLogger(EventCreationBO.class);
	/**
	 * 
	 */
	public EventCreationBO() {
		// TODO Auto-generated constructor stub
	}
	public ResponseDVO populateDropDown() throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventCreationDAO.populateDropDown();
		return responseDVO;
	}
	
public void deleteEvent(RequestDVO requestDVO) throws ApplicationException{
		
		eventCreationDAO.deleteEvent(requestDVO);
	}
	
	/**
	 * This method is used for searching Event Stages
	 * @param requestDVO
	 * @return
	 */
	public ResponseDVO searchEventStages(RequestDVO requestDVO)  throws ApplicationException{
		
		return eventCreationDAO.searchEventStages(requestDVO);
	}
	
	public void addEventStage(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		
		eventCreationDAO.addEventStage(requestDVO);
	}

	public void updateEventStage(RequestDVO requestDVO)  throws ApplicationException{
		// TODO Auto-generated method stub
		
		eventCreationDAO.updateEventStage(requestDVO);
	}
	public void deleteEventStage(RequestDVO requestDVO) throws ApplicationException {
		// TODO Auto-generated method stub
		
		eventCreationDAO.deleteEventStage(requestDVO);
	}
	
	public ResponseDVO getSourceDetails(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventCreationDAO.getSourceDetails(requestDVO);
		return responseDVO;
	}
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2.
	 * Change made to this method in order identify and mark which MTOs in the selected list as Yes and No based on the prod vol exists in the KI. 
	 * @param requestDVO
	 * @return
	 * @throws ApplicationException
	 */
	public ResponseDVO getSelectedRequestedApplicationDetails(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();;
		List<RequestedApplicationDVO> m_lApplAddedList;
		LinkedHashMap<String,String> requestMap = new LinkedHashMap<String, String>();
		List<RequestedApplicationDVO> m_lProdVolumeApplicationListForKIModelYear;
		
		try{
			requestMap = (LinkedHashMap<String,String>) requestDVO.getM_abstractDVO().getObject();
			
			RequestDVO selectedRequestDVO = null;
			EventDVO eventDVO = new EventDVO();
			eventDVO.setM_strEventName(requestMap.get("EVENT_NAME"));
			eventDVO.setM_nEventRevision(Integer.parseInt(requestMap.get("EVENT_REV")));
			selectedRequestDVO = new RequestDVO();
			selectedRequestDVO.setM_abstractDVO(eventDVO);
			//Fetch selected applications
			m_lApplAddedList = eventCreationDAO.getSelectedRequestedApplicationDetails(selectedRequestDVO);
			
			if(null!=m_lApplAddedList && m_lApplAddedList.size()>0 && "MPCE".equals(requestMap.get("MAIN_EVENT_TYPE")) 
					&& !requestMap.get("EVENT_NAME").contains("E2")){//E2 condition to not allow new model MPCE events to access prod vol.
				//get Application list(MTOs) from production volume loaded in CART respective to the current event.
				//Commented this code block as not required as per user business logic.
				
				/*In place to the above commented code block below logic is written. 
				 * Compare with complete prod vol list instead of prior event selected and current months volume.
				 * With this logic we mark the MTOs in the selected applications list which have volume and which do not in the KI.
				 */
				
				//get ACT/BUD Application list(MTOs) from production volume for which production volume exists.
				m_lProdVolumeApplicationListForKIModelYear = eventCreationDAO.getProdVolumeApplicationListForKIModelYear(requestMap.get("KI_YEAR"),
						requestMap.get("MODEL_YEAR"), requestMap.get("EVENT_NAME"), requestMap.get("EVENT_REV"), requestMap.get("PART_EVENT_SOURCE_EVENT_NAME"),requestMap.get("PART_EVENT_SOURCE_EVENT_REV"), 
						requestMap.get("LIST_OF_PREVIOUS_MONTH"), requestMap.get("LIST_OF_FUTURE_BUDGET_MONTH"),  requestMap.get("LIST_OF_FUTURE_BUDGET_MONTH_KITOKI"),
						requestMap.get("BUDGET_TIMING"), requestMap.get("EVENT_TYPE"), requestMap.get("PREVIOUS_MONTH"), "", "", "", "", "", requestMap.get("CURRENT_MONTH"));//Empty string passed as filter params not required.
				
				boolean isRemoved=true;
				if(m_lApplAddedList!=null && !m_lApplAddedList.isEmpty()){
					int ctr=0;
					for(RequestedApplicationDVO allProdVol : m_lApplAddedList){
						//Checking if prod vol is present.
						if(m_lProdVolumeApplicationListForKIModelYear!=null && !m_lProdVolumeApplicationListForKIModelYear.isEmpty()){
							for(RequestedApplicationDVO  applAddedRemoved : m_lProdVolumeApplicationListForKIModelYear){
								if(StringUtils.equals(applAddedRemoved.getM_strPlant(), allProdVol.getM_strPlant()) &&
										StringUtils.equals(applAddedRemoved.getM_strModel(), allProdVol.getM_strModel()) &&
										StringUtils.equals(applAddedRemoved.getM_strMTCType(), allProdVol.getM_strMTCType()) &&
										StringUtils.equals(applAddedRemoved.getM_strMTCOption(), allProdVol.getM_strMTCOption())
								){
									m_lApplAddedList.get(ctr).setM_strIsVolAddedRemove("YES");
									isRemoved = false;
									break;
								} else {
									isRemoved = true;
								}
							}
						}
						//marking the selected record to "NO" if prod vol list is null or MTO does not have vol in the current month and KI.
						if(isRemoved)
							m_lApplAddedList.get(ctr).setM_strIsVolAddedRemove("NO");
						ctr++;
					}	
				}
				ListDVO listDVO = new ListDVO();
				listDVO.setList(m_lApplAddedList);
				responseDVO.setM_abstractDVO(listDVO);
			} else if(null!=m_lApplAddedList && m_lApplAddedList.size()>0 && 
					("BUCE".equals(requestMap.get("MAIN_EVENT_TYPE")) || requestMap.get("EVENT_NAME").contains("E2"))) {
				ListDVO listDVO = new ListDVO();
				listDVO.setList(m_lApplAddedList);
				responseDVO.setM_abstractDVO(listDVO);
			}
			
		} catch (ApplicationException applEx) {
			throw applEx;
		} catch (Exception ex) {
			throwBOException(ex);
		}
		return responseDVO;
	}

	public ResponseDVO deleteSelectedApplications(RequestDVO requestDVO, boolean isloaded) throws ApplicationException{
		ResponseDVO responseDVO = eventCreationDAO.deleteSelectedApplications(requestDVO,isloaded);
		return responseDVO;
	}
	public ResponseDVO getEventStatusList(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventCreationDAO.getEventStatusList(requestDVO);
		return responseDVO;
	}
	public ResponseDVO getGetApplicationList(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventCreationDAO.getGetApplicationList(requestDVO);
		return responseDVO;
	}
	public boolean saveDataEntryDetails(RequestDVO requestDVO) throws ApplicationException{
		boolean isSuccess = false;
		EventDVO eventDVO = new EventDVO();
		if(null != requestDVO && null != requestDVO.getM_abstractDVO()){
			eventDVO = (EventDVO) requestDVO.getM_abstractDVO();
			if(eventDVO.isM_boolIsFrozen()){
				isSuccess =  eventCreationDAO.addDataEntryDetails(requestDVO);
			} else{
				isSuccess =  eventCreationDAO.deleteDataEntryDetails(requestDVO);
			}
		}
		return isSuccess;
	}
	public ResponseDVO getFrameEngineMissionList(RequestDVO requestDVO) throws ApplicationException{
		return eventCreationDAO.getFrameEngineMissionList(requestDVO);
	}
	public ResponseDVO getExchangeRatesList(RequestDVO requestDVO) throws ApplicationException{
		return eventCreationDAO.getExchangeRatesList(requestDVO);
	}
	public ResponseDVO getEventSecurityList(RequestDVO requestDVO) throws ApplicationException{
		return eventCreationDAO.getEventSecurityList(requestDVO);
	}
	public boolean saveExchangeRate(RequestDVO requestDVO) throws ApplicationException{
		boolean isSuccess = false;
		String task = null;
		HashMapDVO hmapDVO = new HashMapDVO();
		if(null != requestDVO && null != requestDVO.getM_abstractDVO()){
			hmapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
			if(null != hmapDVO && null != hmapDVO.getM_hmpMap() && null != hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.TASK)){
				task = String.valueOf(hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.TASK));
				if(null != task && task.equalsIgnoreCase("ADD")){
					isSuccess =  eventCreationDAO.addExchangeRate(requestDVO);
				} else{
					isSuccess =  eventCreationDAO.updateExchangeRate(requestDVO);
				}
			}
		}
		return isSuccess;
	}
	public boolean deleteFrameEnginMissionLink(RequestDVO requestDVO) throws ApplicationException{
		return eventCreationDAO.deleteFrameEnginMissionLink(requestDVO);
	}
	public boolean saveFEMLink(RequestDVO requestDVO) throws ApplicationException{
		boolean isSuccess = false;
		String task = null;
		HashMapDVO hmapDVO = new HashMapDVO();
		if(null != requestDVO && null != requestDVO.getM_abstractDVO()){
			hmapDVO = (HashMapDVO) requestDVO.getM_abstractDVO();
			if(null != hmapDVO && null != hmapDVO.getM_hmpMap() && null != hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.TASK)){
				task = String.valueOf(hmapDVO.getM_hmpMap().get(ApplicationConstantsIF.HMAP_KEY.TASK));
				if(null != task && task.equalsIgnoreCase("ADD")){
					isSuccess =  eventCreationDAO.addFEMLink(requestDVO);
				} else{
					isSuccess =  eventCreationDAO.updateFEMLink(requestDVO);
				}
			}
		}
		return isSuccess;
	}
	
	
	public ResponseDVO searchESSBaseModels(RequestDVO requestDVO)  throws ApplicationException{
		
		return eventCreationDAO.searchESSBaseModels(requestDVO);
	}
	public void addESSBaseModel(RequestDVO requestDVO)  throws ApplicationException{
		eventCreationDAO.addESSBaseModel(requestDVO);
	}
	public void deleteESSBaseModel(RequestDVO requestDVO)  throws ApplicationException{
		eventCreationDAO.deleteESSBaseModel(requestDVO);
	}

	public void deleteEventActivity(RequestDVO requestDVO)  throws ApplicationException{
		eventCreationDAO.deleteEventActivity(requestDVO);
		}
	public void updateRawMaterialSupplier(RequestDVO requestDVO)  throws ApplicationException{
		eventCreationDAO.updateRawMaterialSupplier(requestDVO);
		}

	public ResponseDVO addPartSource(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		boolean b_RecordAlreadyExist  = eventCreationDAO.addSource(requestDVO);
		HashMap<String, Object> hmpMap = new HashMap<String, Object>();
		HashMapDVO hmdvo = new HashMapDVO();
		SourceDVO sourceDVO = (SourceDVO)requestDVO.getM_abstractDVO();
		EventDVO eventDVO = new EventDVO();
		eventDVO.setM_strEventName(sourceDVO.getM_strEventName());
		eventDVO.setM_nEventRevision(sourceDVO.getM_nEventRevision());
		requestDVO.setM_abstractDVO(eventDVO);
		hmpMap.put("selectedPartEventList", eventCreationDAO.getSelectedPartEventList(requestDVO));
		hmpMap.put("b_RecordAlreadyExist", b_RecordAlreadyExist);
		hmdvo.setM_hmpMap(hmpMap );
		responseDVO.setM_abstractDVO(hmdvo);
		return responseDVO;
	}
	public ResponseDVO addCostSource(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		boolean b_RecordAlreadyExist = eventCreationDAO.addSource(requestDVO);
		HashMap<String, Object> hmpMap = new HashMap<String, Object>();
		HashMapDVO hmdvo = new HashMapDVO();
		SourceDVO sourceDVO = (SourceDVO)requestDVO.getM_abstractDVO();
		EventDVO eventDVO = new EventDVO();
		eventDVO.setM_strEventName(sourceDVO.getM_strEventName());
		eventDVO.setM_nEventRevision(sourceDVO.getM_nEventRevision());
		requestDVO.setM_abstractDVO(eventDVO);
		hmpMap.put("selectedCostEventList", eventCreationDAO.getSelectedCostEventList(requestDVO));
		hmpMap.put("b_RecordAlreadyExist", b_RecordAlreadyExist);
		hmdvo.setM_hmpMap(hmpMap );
		responseDVO.setM_abstractDVO(hmdvo);
		return responseDVO;
	}
	
	public List<SourceDVO> getSelectedCostSourceActToBudEventList(RequestDVO requestDVO) throws ApplicationException{
		return eventCreationDAO.getSelectedCostEventForActToBud(requestDVO);
	}
	
	public ResponseDVO addCostSourceBudgetEvent(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		boolean b_RecordAlreadyExist = eventCreationDAO.addCostSourceBudgetEvent(requestDVO);
		HashMap<String, Object> hmpMap = new HashMap<String, Object>();
		HashMapDVO hmdvo = new HashMapDVO();
		SourceDVO sourceDVO = (SourceDVO)requestDVO.getM_abstractDVO();
		EventDVO eventDVO = new EventDVO();
		eventDVO.setM_strEventName(sourceDVO.getM_strEventName());
		eventDVO.setM_nEventRevision(sourceDVO.getM_nEventRevision());
		requestDVO.setM_abstractDVO(eventDVO);
		hmpMap.put("selectedCostEventList", eventCreationDAO.getSelectedCostEventForActToBud(requestDVO));
		hmpMap.put("b_RecordAlreadyExist", b_RecordAlreadyExist);
		hmdvo.setM_hmpMap(hmpMap );
		responseDVO.setM_abstractDVO(hmdvo);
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
		ResponseDVO responseDVO = new ResponseDVO();
		boolean b_RecordAlreadyExist = eventCreationDAO.addSource(requestDVO);
		HashMap<String, Object> hmpMap = new HashMap<String, Object>();
		HashMapDVO hmdvo = new HashMapDVO();
		SourceDVO sourceDVO = (SourceDVO)requestDVO.getM_abstractDVO();
		EventDVO eventDVO = new EventDVO();
		eventDVO.setM_strEventName(sourceDVO.getM_strEventName());
		eventDVO.setM_nEventRevision(sourceDVO.getM_nEventRevision());
		requestDVO.setM_abstractDVO(eventDVO);
		hmpMap.put("selectedCostSourceNewModelEventList", eventCreationDAO.getSelectedCostSourceNewModelEventList(requestDVO));
		hmpMap.put("b_RecordAlreadyExist", b_RecordAlreadyExist);
		hmdvo.setM_hmpMap(hmpMap);
		responseDVO.setM_abstractDVO(hmdvo);
		return responseDVO;
	}
	
	public ResponseDVO addInvestmentSource(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		boolean b_RecordAlreadyExist = eventCreationDAO.addSource(requestDVO);
		HashMap<String, Object> hmpMap = new HashMap<String, Object>();
		HashMapDVO hmdvo = new HashMapDVO();
		SourceDVO sourceDVO = (SourceDVO)requestDVO.getM_abstractDVO();
		EventDVO eventDVO = new EventDVO();
		eventDVO.setM_strEventName(sourceDVO.getM_strEventName());
		eventDVO.setM_nEventRevision(sourceDVO.getM_nEventRevision());
		requestDVO.setM_abstractDVO(eventDVO);
		hmpMap.put("selectedInvestmentEventList", eventCreationDAO.getSelectedInvestmentEventList(requestDVO));
		hmpMap.put("b_RecordAlreadyExist", b_RecordAlreadyExist);
		hmdvo.setM_hmpMap(hmpMap );
		responseDVO.setM_abstractDVO(hmdvo);
		return responseDVO;
	}
	public void deleteSource(RequestDVO requestDVO) throws ApplicationException{
		eventCreationDAO.deleteSource(requestDVO);
	}
	
	public void deleteCostSourceNewModel(RequestDVO requestDVO) throws ApplicationException{
		eventCreationDAO.deleteCostSourceNewModel(requestDVO);
	}
	
	public List<SourceDVO> getSelectedCostSourceNewModelEventList(RequestDVO requestDVO) throws ApplicationException{
		return eventCreationDAO.getSelectedCostSourceNewModelEventList(requestDVO);
	}

	public ResponseDVO getHighestRevision(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventCreationDAO.getHighestRevision(requestDVO);
		return responseDVO;
	}
	public void addEditApplicationDetails(RequestDVO requestDVO) throws ApplicationException{
		eventCreationDAO.addEditApplicationDetails(requestDVO);
	}
	public void addIndividualApp(RequestDVO requestDVO) throws ApplicationException{
		eventCreationDAO.addApplications(requestDVO);
	}
	public void addApplications(RequestDVO requestDVO) throws ApplicationException{
		eventCreationDAO.addApplications(requestDVO);
	}
	public ResponseDVO addAllApplications(RequestDVO requestDVO) throws ApplicationException{
		return eventCreationDAO.addAllApplications(requestDVO);
	}
	public ResponseDVO searchMTODetails(RequestDVO requestDVO) throws ApplicationException {
		return eventCreationDAO.searchMTODetails(requestDVO);
	}
	public void createUpdateEvent(RequestDVO requestDVO) throws ApplicationException{

		eventCreationDAO.createUpdateEvent(requestDVO);
	}
	public ResponseDVO getEventDetails(RequestDVO requestDVO)  throws ApplicationException{
		return eventCreationDAO.getEventDetails(requestDVO);
		}
	public ResponseDVO getCostChangeReasonList(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventCreationDAO.getCostChangeReasonList(requestDVO);
		return responseDVO;
	}
	public ResponseDVO modifyCostChangeReason(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventCreationDAO.modifyCostChangeReason(requestDVO);
		return responseDVO;
	}
	public boolean checkIfEventAvailable(RequestDVO requestDVO) throws ApplicationException{
		boolean bAvailableFlag;
		bAvailableFlag = eventCreationDAO.checkIfEventAvailable(requestDVO);
		return bAvailableFlag;
	}
	public boolean checkIfCostChangeReasonAvailable(RequestDVO requestDVO) throws ApplicationException{
		boolean bAvailableFlag;
		bAvailableFlag = eventCreationDAO.checkIfCostChangeReasonAvailable(requestDVO);
		return bAvailableFlag;
	}
	public ResponseDVO deleteCostChanges(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventCreationDAO.deleteCostChanges(requestDVO);
		return responseDVO;
	}
	public ResponseDVO getEventSecurityCode(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = null;
		responseDVO = eventCreationDAO.getEventSecurityCode(requestDVO);
		return responseDVO;
	}

	public ResponseDVO getNewModelEventListForE2a(RequestDVO requestDVO) throws ApplicationException {
		UserInfoDVO userInfoDVO = requestDVO.getM_userInfoDVO();
		Object params[] = null;
		if(userInfoDVO != null){
			if(userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.ADMINISTRATOR.value)){
				params = new Object[] {"%ACT"};
			}
			else if(userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.PSPADMINISTRATOR.value)){
				params = new Object[] {"%PSP"};
			}else if(userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.MEX_ADMIN.value)){
				params = new Object[] {"%MEX"};
			}
		}
		
		ResponseDVO responseDVO = eventCreationDAO.getNewModelEventListForE2a(params);
		return responseDVO;
	}
	
	public ResponseDVO getActualEventListForE2a(RequestDVO requestDVO) throws ApplicationException {
		UserInfoDVO userInfoDVO = requestDVO.getM_userInfoDVO();
		Object params[] = null;
		if(userInfoDVO != null){
			if(userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.ADMINISTRATOR.value)){
				params = new Object[] {"%ACT"};
			}
			else if(userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.PSPADMINISTRATOR.value)){
				params = new Object[] {"%PSP"};
			}else if(userInfoDVO.getM_strCurrentRole().equalsIgnoreCase(ApplicationConstantsIF.USER_APP_CONSTANTS.USER_ROLES.MEX_ADMIN.value)){
				params = new Object[] {"%MEX"};
			}
		}
		
		ResponseDVO responseDVO = eventCreationDAO.getActualEventListForE2a(params);
		return responseDVO;
	}
	
	public ResponseDVO createUpdateE2aEvent(RequestDVO requestDVO) throws ApplicationException {
		ResponseDVO responseDVO = eventCreationDAO.createUpdateE2aEvent(requestDVO);
		return responseDVO;
	}
	
	public ResponseDVO getE2aEventDetails(RequestDVO requestDVO)  throws ApplicationException{
		ResponseDVO responseDVO = eventCreationDAO.getE2aEventDetails(requestDVO);
		return responseDVO;
	}
	
	public ResponseDVO viewCopyBOMList(RequestDVO requestDVO) throws ApplicationException{
		
		ResponseDVO responseDVO = null;
		responseDVO = eventCreationDAO.viewCopyBOMList(requestDVO);
		return responseDVO;
	}

	/**
	 * Project Id: PR03601 CART 2 Phase 2:
	 * This method fetches the Application list(MTOs) from production volume loaded in CART.
	 * @param requestDVO
	 * @return
	 * @throws ApplicationException
	 */
	public ResponseDVO getProdVolumeApplicationList(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		List<RequestedApplicationDVO> m_lProdVolumeApplicationListForKIModelYear;
		List<RequestedApplicationDVO> m_lActualProdVolApplListCurrMonth;
		List<RequestedApplicationDVO> m_lApplSelectedListInPreviousEvent;
		List<RequestedApplicationDVO> m_lApplAddedRemovedList;
		List<RequestedApplicationDVO> m_lApplAddedList;
		RequestedApplicationDVO addedRequestedApplicationDVO;
		RequestedApplicationDVO removedRequestedApplicationDVO;
		LinkedHashMap<String,String> requestMap = new LinkedHashMap<String, String>();
		HashMap hMap = new HashMap();
		HashMapDVO hashMapDVO = new HashMapDVO();
		try{
			requestMap = (LinkedHashMap<String,String>) requestDVO.getM_abstractDVO().getObject();
			
			//get ACT/BUD Application list(MTOs) from production volume for which production volume exists.
			m_lProdVolumeApplicationListForKIModelYear = eventCreationDAO.getProdVolumeApplicationListForKIModelYear(requestMap.get("KI_YEAR"),
					requestMap.get("MODEL_YEAR"), requestMap.get("EVENT_NAME"), requestMap.get("EVENT_REV"), requestMap.get("PART_EVENT_SOURCE_EVENT_NAME"),requestMap.get("PART_EVENT_SOURCE_EVENT_REV"), 
					requestMap.get("LIST_OF_PREVIOUS_MONTH"), requestMap.get("LIST_OF_FUTURE_BUDGET_MONTH"), requestMap.get("LIST_OF_FUTURE_BUDGET_MONTH_KITOKI"),
					requestMap.get("BUDGET_TIMING"), requestMap.get("EVENT_TYPE"), requestMap.get("PREVIOUS_MONTH"), requestMap.get("TARGET_PLANT")
					, requestMap.get("MODEL_YEAR"), requestMap.get("MODEL"), requestMap.get("MODEL_TYPE"), requestMap.get("MODEL_OPTION"), requestMap.get("CURRENT_MONTH"));
		
			//fetch already added Application and remove from the final list.
			RequestDVO selectedRequestDVO = null;
			EventDVO eventDVO = new EventDVO();
			eventDVO.setM_strEventName(requestMap.get("EVENT_NAME"));
			eventDVO.setM_nEventRevision(Integer.parseInt(requestMap.get("EVENT_REV")));
			selectedRequestDVO = new RequestDVO();
			selectedRequestDVO.setM_abstractDVO(eventDVO);	
			m_lApplAddedList = eventCreationDAO.getSelectedRequestedApplicationDetails(selectedRequestDVO);
			if(null!=m_lProdVolumeApplicationListForKIModelYear && null!=m_lApplAddedList){
				m_lProdVolumeApplicationListForKIModelYear.removeAll(m_lApplAddedList);
			}
			hMap.put(ApplicationConstantsIF.HMAP_KEY.REQUESTED_APP_PROD_VOL_APPL, m_lProdVolumeApplicationListForKIModelYear);
	        hashMapDVO.setM_hmpMap(hMap);
	        responseDVO.setM_abstractDVO(hashMapDVO); 
		
		} catch (ApplicationException applEx) {
			throw applEx;
		} catch (Exception ex) {
			throwBOException(ex);
		}
		return responseDVO;
	}
	
	//TODO - Remove this code block later after UAT is done for UC 1.
	
	/**
	 * Project Id: PR03601 CART 2 Phase 2:
	 * Exception occurred in BO is handled here.
	 * @param ex
	 * @return
	 */
	private ApplicationException throwBOException(Exception ex){
		logger.debug("Exception message: "+ex.getMessage());
		ExceptionType exceptionType = ExceptionType.EXCEPTION_ERROR;
		ExceptionMessage exceptionMessage = new ExceptionMessage( exceptionType.getExceptionMessage(), null);
		return new ApplicationException(exceptionMessage,ExceptionType.EXCEPTION_ERROR);
	}
	
	public String compareEventEndDateDailyCostLoadDate(RequestDVO requestDVO)  throws ApplicationException{
		SourceDVO sourceDVO = (SourceDVO)requestDVO.getM_abstractDVO();
		String eventBeginDate = eventCreationDAO.compareEventEndDateDailyCostLoadDate(sourceDVO.getM_strPreviousEventEndDate(),sourceDVO.getM_strPriorEventName(), sourceDVO.getM_nPriorEventRevision());
		return eventBeginDate;
	}
	
	public String fetchEventLoadDate(RequestDVO requestDVO)  throws ApplicationException{
		EventDVO eventDVO = (EventDVO)requestDVO.getM_abstractDVO();
		String eventLoadDate = eventCreationDAO.fetchEventLoadDate(eventDVO.getM_strEventName(), eventDVO.getM_nEventRevision());
		return eventLoadDate;
	}
	
	public ResponseDVO addPartCostSourceForIPS(RequestDVO requestDVO) throws ApplicationException{
		ResponseDVO responseDVO = new ResponseDVO();
		responseDVO  = eventCreationDAO.addPartCostSourceForIPS(requestDVO);
		return responseDVO;
	}
	public String populateDailyCostLoadDate(String eventName, int revNo)  throws ApplicationException{
		return eventCreationDAO.populateDailyCostLoadDate(eventName,revNo);
	}
	
	public boolean createBIMEvent(RequestDVO requestDVO) throws ApplicationException{
		boolean isSuccess = false;
		EventDVO eventDVO = new EventDVO();
		if(null != requestDVO && null != requestDVO.getM_abstractDVO()){
			eventDVO = (EventDVO) requestDVO.getM_abstractDVO();
			isSuccess =  eventCreationDAO.createBIMEvent(requestDVO);
			
		}
		return isSuccess;
	}
	
	public boolean validateBIMEventName(String eventName) throws ApplicationException{
		
		return eventCreationDAO.validateBIMEventName(eventName);
	}
	
}

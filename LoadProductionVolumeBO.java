package com.honda.cart2.batch.bo;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.output.ByteArrayOutputStream;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.logging.log4j.LogManager; import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import com.honda.cart2.batch.dao.EmailNotificationDAO;
import com.honda.cart2.batch.dao.LoadMonthlyActualVolumeDVO;
import com.honda.cart2.batch.dao.LoadProductionVolumeDAO;
import com.honda.cart2.common.dvo.HashMapDVO;
import com.honda.cart2.common.dvo.ResponseDVO;
import com.honda.cart2.common.util.BatchConstantsIF;
import com.honda.cart2.common.util.Cart2ConfigHolder;
import com.honda.cart2.common.util.Utility;



public class LoadProductionVolumeBO {

	protected static final Logger log = LogManager.getLogger(LoadProductionVolumeBO.class);
	//DAO class required for this BO
	@Autowired
	private LoadProductionVolumeDAO loadProductionVolumeDAO;

	public LoadProductionVolumeDAO getLoadProductionVolumeDAO() {
		return loadProductionVolumeDAO;
	}
	public void setLoadProductionVolumeDAO(LoadProductionVolumeDAO loadProductionVolumeDAO) {
		this.loadProductionVolumeDAO = loadProductionVolumeDAO;
	}

	public void loadProductionVolumeAct() throws Exception{
		log.info("Entering loadProductionVolumeAct method-LoadProductionVolumeBO");
		ResponseDVO responseDVO = null;
		try{
			responseDVO = loadProductionVolumeDAO.getActualMonthlyVolumeDetails();
			List<LoadMonthlyActualVolumeDVO> listActualVolume=new ArrayList<LoadMonthlyActualVolumeDVO>();
			listActualVolume=(ArrayList)((HashMapDVO)responseDVO.getM_abstractDVO()).getM_hmpMap().get("actualVolume");
			loadProductionVolumeDAO.insertActualMonthlyVolumeDetails(listActualVolume);
			loadProductionVolumeDAO.compareMTOAndSendEmailNotificationIfNew();
			loadProductionVolumeDAO.sendSuccessEmailNotification();
		}catch(Exception ex){
			log.error("Exception in LoadProductionVolumeDAO::loadProductionVolumeAct->",ex);
			throw ex;
		}
		log.info("Exiting loadProductionVolumeAct method-LoadProductionVolumeBO");
	}

	public void loadVolumeDataToStaging() throws Exception{
		log.info("Entering loadVolumeDataToStaging method-LoadProductionVolumeBO");
		ResponseDVO responseDVO = null;
		HashMap<String,String> plantMappingSAP = new HashMap<String, String>();
		List<LoadMonthlyActualVolumeDVO> m_arlActualVolume = new ArrayList<LoadMonthlyActualVolumeDVO>();
		List plantSourceFile = new ArrayList();
		LoadMonthlyActualVolumeDVO loadMonthlyActualVolumeDVO;
		try{
			//Retrieve Data from PreStaging FCAPS1 for the plants - HCL,HDM,PMC & Load to Staging tbl FCAPS2
			loadDataFromPreStaging();

			//Retrieve data from SAP files for the plants - MAP,ELP,HSC,HMI,HMA,HCM
			String line = "";
			String hostname = "DOMAIN";
			String user = "USER_NAME";
			String pass = "PASSWORD";
			String filePath="ACTUAL_VOLUME_FILE_PATH";

			HashMap<String,String> properties = Cart2ConfigHolder.getAllProperties();

			hostname=properties.get(hostname);
			user=properties.get(user);
			pass=properties.get(pass);
			filePath=properties.get(filePath);

			log.info("\n Host Name = " + hostname);
			FTPClient ftpClient = new FTPClient();
			ftpClient.connect(hostname);
			log.info("\n HostName..Credentials  Username = " + user + "  Password = " + pass);
			ftpClient.login(user, pass);
			log.info("\n Login Successful..Filepath =" + filePath);
			ftpClient.enterLocalPassiveMode();
			ftpClient.changeWorkingDirectory(filePath);
			boolean f2 = ftpClient.setFileType(FTPClient.BINARY_FILE_TYPE);

			String[] filesOnServer = ftpClient.listNames(filePath);

			if(null != filesOnServer && filesOnServer.length > 1){

				plantMappingSAP = loadProductionVolumeDAO.searchPlantMappingSAP();
				//CPT-267 - start Job failure notification 
				for (Map.Entry mapElement : plantMappingSAP.entrySet()) { 
					String plant = (String)mapElement.getValue();
					plantSourceFile.add(plant);
				}
				//CPT-267 - End 
				for(int i=0; i<filesOnServer.length; i++){

					if(!filesOnServer[i].equals(filePath + "/PROCESSED")){

						/*if(!FTPReply.isPositiveIntermediate(ftpClient.getReplyCode())) {
							ftpClient.completePendingCommand();
						}*/

						String plantFile = (filesOnServer[i].split("//ACTUAL_VOLUME/"))[1];
						//InputStream inputStream = ftpClient.retrieveFileStream(filePath + "//" + plantFile);

						ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
						boolean b_retrieveFile = ftpClient.retrieveFile(filesOnServer[i], outputStream);
						InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
						log.info("\n InputStream successful for file : "+filePath);
						log.info("\n NATE: Plant File Path used for SubString -> " + plantFile);
						

						String plantCode = plantFile.substring(11, 14);
						if(!Utility.isStringNullOrEmpty(plantCode) && !Utility.isStringNullOrEmpty(plantMappingSAP.get(plantCode))){
							plantSourceFile.remove(plantMappingSAP.get(plantCode));
							//SAP File Format: .csv & Data Format: Refer columns C(Year & Month),G(Model & Type),N(Actual Volume)
							if(plantMappingSAP.get(plantCode).equalsIgnoreCase("HSC")){
								if(null != inputStream){
									BufferedReader br = new BufferedReader(new InputStreamReader(inputStream)); 
									while ((line = br.readLine()) != null) {

										// use comma as separator
										String[] row = line.split(",");
										if(!Utility.isStringNullOrEmpty(row[0])){
											loadMonthlyActualVolumeDVO = new LoadMonthlyActualVolumeDVO();
											Date date;
											date = new SimpleDateFormat("MMM").parse((row[2].split("\\."))[1]);
											SimpleDateFormat formatter = new SimpleDateFormat("MM");
											String monthnumber=formatter.format(date);
											int KIYear=convertYearMonthToKIYear(Integer.parseInt((row[2].split("\\."))[0]), Integer.parseInt(monthnumber));

											loadMonthlyActualVolumeDVO.setM_strKi_Year(String.valueOf(KIYear));
											loadMonthlyActualVolumeDVO.setM_strMonth((monthnumber.charAt(0)!='0') ? monthnumber : monthnumber.substring(1));
											loadMonthlyActualVolumeDVO.setM_strPlant_Loc_Code(plantMappingSAP.get(plantCode));
											loadMonthlyActualVolumeDVO.setM_strModel(row[6].substring(0,4));
											loadMonthlyActualVolumeDVO.setM_strModel_Dev_Code(row[6].substring(1,4));
											loadMonthlyActualVolumeDVO.setM_strModel_Type(row[6].substring(4));
											loadMonthlyActualVolumeDVO.setM_strMonthly_Veh_Qty(row[13]);
											m_arlActualVolume.add(loadMonthlyActualVolumeDVO);
										}
									}
								}
							}

							//SAP File Format: .txt & Data Format: Refer columns C(Year & Month),F(Model & Type),M(Actual Volume)
							else if(plantMappingSAP.get(plantCode).equalsIgnoreCase("MAP") || plantMappingSAP.get(plantCode).equalsIgnoreCase("ELP") ||
									plantMappingSAP.get(plantCode).equalsIgnoreCase("HMIN") || plantMappingSAP.get(plantCode).equalsIgnoreCase("HCM") ||
									plantMappingSAP.get(plantCode).equalsIgnoreCase("HMA")){
								if(null != inputStream){
									BufferedReader br = new BufferedReader(new InputStreamReader(inputStream));
									while ((line = br.readLine()) != null) {

										//Replace whitespace chars between columns by comma
										String newLine = line.replaceAll("^ +| +$|( )+", ",");
										// use comma as separator
										String[] row = newLine.split(",");
										if(!Utility.isStringNullOrEmpty(row[0])){ 
											loadMonthlyActualVolumeDVO = new LoadMonthlyActualVolumeDVO();
											Date date;
											date = new SimpleDateFormat("MMM").parse((row[2].split("\\."))[1]);
											SimpleDateFormat formatter = new SimpleDateFormat("MM");
											String monthnumber=formatter.format(date);
											int KIYear=convertYearMonthToKIYear(Integer.parseInt((row[2].split("\\."))[0]), Integer.parseInt(monthnumber));

											loadMonthlyActualVolumeDVO.setM_strKi_Year(String.valueOf(KIYear));
											loadMonthlyActualVolumeDVO.setM_strMonth((monthnumber.charAt(0)!='0') ? monthnumber : monthnumber.substring(1));
											loadMonthlyActualVolumeDVO.setM_strPlant_Loc_Code(plantMappingSAP.get(plantCode));
											loadMonthlyActualVolumeDVO.setM_strModel(row[5].substring(0,4));
											loadMonthlyActualVolumeDVO.setM_strModel_Dev_Code(row[5].substring(1,4));
											loadMonthlyActualVolumeDVO.setM_strModel_Type(row[5].substring(4));
											loadMonthlyActualVolumeDVO.setM_strMonthly_Veh_Qty(row[12].replaceFirst("^0+(?!$)", "")); //remove leading 0
											m_arlActualVolume.add(loadMonthlyActualVolumeDVO);
										}
									}
								}
							}


							log.info("\n Processed file : " + filePath);

							if(null != inputStream){
								String existingFilepath = filePath + "//" + plantFile;
								String newFilepath = (filesOnServer[i].split("INAEPBF"))[0] + "/PROCESSED//" + plantFile;
								/*int success = ftpClient.sendCommand(FTPCommand.RENAME_FROM, existingFilepath);
								int success2 = ftpClient.sendCommand(FTPCommand.RENAME_TO, newFilepath);*/
								boolean success = ftpClient.rename(existingFilepath,newFilepath);
								if(success)
									log.info("\n Archive successful for file : " + filePath);

								/*boolean b_copyFile = ftpClient.storeFile((filesOnServer[0].split("INAEPBF"))[0] + "/PROCESSED//" + plantFile, is);
								if(b_copyFile){
								boolean b_deleteFile = ftpClient.deleteFile(filesOnServer[0]);
								if(b_deleteFile)
								log.info("\n Archive successful for file : " + filePath);*/
							}
							inputStream.close();
						}
					}
				}
			}

			//Fetch Model Year from TIMDL1 & Destination from FCAPS1
			List<LoadMonthlyActualVolumeDVO> m_arlActualVolumeOtherPlants = new ArrayList<LoadMonthlyActualVolumeDVO>();
			if(!Utility.isListNullOrEmpty(m_arlActualVolume)){
				responseDVO = loadProductionVolumeDAO.fetchModelYearDestination(m_arlActualVolume);
				m_arlActualVolumeOtherPlants = (ArrayList)((HashMapDVO)responseDVO.getM_abstractDVO()).getM_hmpMap().get("StagingData");
			}

			//Load SAP data into Staging tbl FCAPS2
			if(!Utility.isListNullOrEmpty(m_arlActualVolumeOtherPlants)){
				loadProductionVolumeDAO.insertDataIntoStaging(m_arlActualVolumeOtherPlants);
				log.info("\n Inserted files : ");
			}
			//CPT-267 - start Job failure notification 
			boolean validateSourceFile = loadProductionVolumeDAO.validateSourceFile();
			if(validateSourceFile){
				if(plantSourceFile.size()>0){
					EmailNotificationBO emailNotificationBO = new EmailNotificationBO();
					String mailBody = "<br>CART Batch Failed: ACTUAL LOAD PRODUCTION VOLUME - Source File missing for "+plantSourceFile;
					String mailSubject = "CART Batch Failed: ACTUAL LOAD PRODUCTION VOLUME - Source File missing";
					String batchJobName = "LOAD_PRODUCTION_VOLUME";
					emailNotificationBO.sendEmailNotification(BatchConstantsIF.EMAIL_SEND_REASON.Exception.value(), mailBody, mailSubject, batchJobName, null, null);
				}
			}
			//CPT-267 - end
			ftpClient.logout();
			ftpClient.disconnect();

		}catch(Exception ex){
			log.error("Exception in LoadProductionVolumeDAO::loadVolumeDataToStaging->",ex);
			throw ex;
		}
		log.info("Exiting loadVolumeDataToStaging method-LoadProductionVolumeBO");
	}

	private void loadDataFromPreStaging() throws Exception{
		log.info("Entering loadDataFromPreStaging method-LoadProductionVolumeBO");
		ResponseDVO responseDVO = null;
		try{
			//Retrieve data for HDM,HCL,PMC from PreStaging tbl FCAPS1
			responseDVO = loadProductionVolumeDAO.loadDataFromPreStaging();
			List<LoadMonthlyActualVolumeDVO> m_arlPreStagingActualVolume=new ArrayList<LoadMonthlyActualVolumeDVO>();
			m_arlPreStagingActualVolume=(ArrayList)((HashMapDVO)responseDVO.getM_abstractDVO()).getM_hmpMap().get("PreStagingData");

			//Load data for HDM,HCL,PMC into Staging tbl FCAPS2
			loadProductionVolumeDAO.insertDataIntoStaging(m_arlPreStagingActualVolume);

		}catch(Exception ex){
			log.error("Exception in loadDataFromPreStaging::loadProductionVolumeAct->",ex);
			throw ex;
		}
		log.info("Exiting loadDataFromPreStaging method-LoadProductionVolumeBO");

	}

	private static int  convertYearMonthToKIYear(int year, int month) {
		int factor = 1923;
		int KIYear = 0 ;
		if (month >=1   && month <=3) {
			KIYear = year - factor - 1;				
		} else if  (month >=4   && month <=12)  {
			KIYear = year - factor;
		}
		return KIYear;
	}
}

package com.tlabs.omniretailerservices.dao;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.QueryTimeoutException;

import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.JDBCConnectionException;
import org.hibernate.exception.SQLGrammarException;

import com.google.gson.Gson;
import com.tlabs.omniretailerservices.beans.ResponseHeader;
import com.tlabs.omniretailerservices.models.FacilityMaster;
import com.tlabs.omniretailerservices.models.FacilityMasterChild;
import com.tlabs.omniretailerservices.models.FleetDetails;
import com.tlabs.omniretailerservices.models.ZoneDetails;
import com.tlabs.omniretailerservices.util.Constants;
import com.tlabs.omniretailerservices.util.CustomerDBDetails;
import com.tlabs.omniretailerservices.util.DateTimeUtils;
import com.tlabs.omniretailerservices.util.JSONConversion;
import com.tlabs.omniretailerservices.util.Utilities;

public class FacilityMasterDao {

	public String createFacilityMaster(FacilityMaster facilityMasterDetails) {

		ResponseHeader resHeaderObj=null;
		CustomerDBDetails customerDBDetails=null;
		SessionFactory sessionFactory = null;
		Session session=null;
		Transaction transaction=null;
		String customerId=null;
		FacilityMaster responseObj=null;
		SimpleDateFormat timeFormatter=null;
		try{
			customerId=facilityMasterDetails.getRequestHeader().getCustomerId();
			responseObj=new FacilityMaster();
			resHeaderObj = new ResponseHeader();
			customerDBDetails = new CustomerDBDetails();
			timeFormatter = new SimpleDateFormat("HH:mm:ss");
			sessionFactory = customerDBDetails.checkCustomerStatusWithToken(customerId,resHeaderObj, facilityMasterDetails.getRequestHeader()); 
			if(sessionFactory!=null){
				session = sessionFactory.openSession();
				transaction = session.beginTransaction();
				String hql = "select count(f) from FacilityMaster f where f.location = :location and f.roomNo = :roomNo";
				Query query = session.createQuery(hql);
				query.setParameter("location", facilityMasterDetails.getLocation());
				query.setParameter("roomNo", facilityMasterDetails.getRoomNo());

				Long count = (Long) query.uniqueResult();

				if (count != null && count > 0) {
				    resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				    resHeaderObj.setResponseMessage("Room No. already exists in the given location");
				    responseObj.setResponseHeader(resHeaderObj);
				    return new Gson().toJson(responseObj);
				} 

				session= sessionFactory.openSession(); 
				transaction=session.beginTransaction();
				facilityMasterDetails.setCreatedDate(new Date());
				facilityMasterDetails.setUpdatedDate(new Date());
				facilityMasterDetails.setUserName(facilityMasterDetails.getRequestHeader().getUserName());
				facilityMasterDetails.setRoleName(facilityMasterDetails.getRequestHeader().getRole());
				String startTimeStr = facilityMasterDetails.getStartTimeStr();
				String endTimeStr = facilityMasterDetails.getEndTimeStr();
				
				facilityMasterDetails.setStartTime(new java.sql.Time(timeFormatter.parse(startTimeStr).getTime()));
				facilityMasterDetails.setEndTime(new java.sql.Time(timeFormatter.parse(endTimeStr).getTime()));
				facilityMasterDetails.setFacilityId(facilityMasterDetails.getLocation().concat(facilityMasterDetails.getRoomNo()));
				
				session.save(facilityMasterDetails);
				for (FacilityMasterChild facilitymasterChild : facilityMasterDetails.getFacilityMasterChild()) {
					facilitymasterChild.setFacilityId(facilityMasterDetails.getLocation().concat(facilityMasterDetails.getRoomNo()));
					String serviceDurStr =facilitymasterChild.getServiceDurationStr();
					facilitymasterChild.setServiceDuration(new java.sql.Time(timeFormatter.parse(serviceDurStr).getTime()));
					session.save(facilitymasterChild);
				}
				transaction.commit();

				resHeaderObj.setResponseCode(Utilities.getMessage("RC_SUCCESS"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("RM_SUCCESS"));
				responseObj.setResponseHeader(resHeaderObj);
			}else{
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("CUSTOMER_IDNOT_FOUND"));
				responseObj.setResponseHeader(resHeaderObj);
			}}catch (JDBCConnectionException jdbcException) {
				jdbcException.printStackTrace();
				if (transaction != null)
					transaction.rollback(); 
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("HIBERNATE_DATABASE_CONNECTION_PROBLEM"));
				responseObj.setResponseHeader(resHeaderObj);
			}catch (SQLGrammarException grammerException) {
				grammerException.printStackTrace();
				transaction.rollback(); 
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("HIBERNATE_SQL_QUERY_WRONG"));
				responseObj.setResponseHeader(resHeaderObj);
			}catch (ConstraintViolationException constraintException) {
				constraintException.printStackTrace();
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("ASSERT_NAME_ALREADY_EXIST"));
				responseObj.setResponseHeader(resHeaderObj);
			}catch (QueryTimeoutException timeOutException) {
				timeOutException.printStackTrace();
				if (transaction != null)
					transaction.rollback(); 
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("HIBERNATE_QUERY_TIME_OUT"));
				responseObj.setResponseHeader(resHeaderObj);
			}catch (NumberFormatException numberFormatException) {
				numberFormatException.printStackTrace();
				if (transaction != null)
					transaction.rollback();
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("HIBERNATE_QUERY_TIME_OUT"));
				responseObj.setResponseHeader(resHeaderObj);
			}catch (Exception e) {
				e.printStackTrace();
				if (transaction != null)
					transaction.rollback(); 
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("RM_EXCEPTION"));
				responseObj.setResponseHeader(resHeaderObj);
			}finally{
				if (session != null)
					session.close();
			}
		return new Gson().toJson(responseObj);
	}

	public String updateFacilityMaster(FacilityMaster facilityMasterDetails) {

		ResponseHeader resHeaderObj=null;
		CustomerDBDetails customerDBDetails=null;
		SessionFactory sessionFactory = null;
		Session session=null;
		Transaction transaction=null;
		String customerId=null;
		FacilityMaster responseObj=null;
		SimpleDateFormat timeFormatter=null;
		try{
			timeFormatter = new SimpleDateFormat("HH:mm:ss");
			customerId=facilityMasterDetails.getRequestHeader().getCustomerId();
			responseObj=new FacilityMaster();
			resHeaderObj = new ResponseHeader();
			customerDBDetails = new CustomerDBDetails();
			sessionFactory = customerDBDetails.checkCustomerStatusWithToken(customerId,resHeaderObj, facilityMasterDetails.getRequestHeader()); 
			if(sessionFactory!=null){
				session= sessionFactory.openSession(); 
				transaction=session.beginTransaction();
				FacilityMaster masterObj=(FacilityMaster)session.get(FacilityMaster.class, facilityMasterDetails.getFacilityId());
				if(masterObj!=null){
					facilityMasterDetails.setCreatedDate(masterObj.getCreatedDate());
					facilityMasterDetails.setUpdatedDate(new Date());
					facilityMasterDetails.setUserName(facilityMasterDetails.getRequestHeader().getUserName());
					facilityMasterDetails.setRoleName(facilityMasterDetails.getRequestHeader().getRole());
					
					String startTimeStr = facilityMasterDetails.getStartTimeStr();
					String endTimeStr = facilityMasterDetails.getEndTimeStr();

					facilityMasterDetails.setStartTime(new java.sql.Time(timeFormatter.parse(startTimeStr).getTime()));
					facilityMasterDetails.setEndTime(new java.sql.Time(timeFormatter.parse(endTimeStr).getTime()));
					session.merge(facilityMasterDetails);
					
					Query delFacilityMasterChild = session.createQuery("delete from FacilityMasterChild where facilityId = :facilityId");
					delFacilityMasterChild.setParameter("facilityId", facilityMasterDetails.getFacilityId());		
					delFacilityMasterChild.executeUpdate();

					for(FacilityMasterChild fd :facilityMasterDetails.getFacilityMasterChild())
					{
						fd.setFacilityId(facilityMasterDetails.getFacilityId());
						String serviceDurStr =fd.getServiceDurationStr();
						fd.setServiceDuration(new java.sql.Time(timeFormatter.parse(serviceDurStr).getTime()));
						session.save(fd);
					}
					transaction.commit();
					resHeaderObj.setResponseCode(Utilities.getMessage("RC_SUCCESS"));
					resHeaderObj.setResponseMessage(Utilities.getMessage("RM_SUCCESS"));
					responseObj.setResponseHeader(resHeaderObj);
				}else{
					resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
					resHeaderObj.setResponseMessage(Utilities.getMessage("RM_ASSET_NAME_NOT_EXIST"));
					responseObj.setResponseHeader(resHeaderObj);
				}}else{
					resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
					resHeaderObj.setResponseMessage(Utilities.getMessage("CUSTOMER_IDNOT_FOUND"));
					responseObj.setResponseHeader(resHeaderObj);
				}}catch (JDBCConnectionException jdbcException) {
					jdbcException.printStackTrace();
					if (transaction != null)
						transaction.rollback();
					resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
					resHeaderObj.setResponseMessage(Utilities.getMessage("HIBERNATE_DATABASE_CONNECTION_PROBLEM"));
				}catch (SQLGrammarException grammerException) {
					grammerException.printStackTrace();
					transaction.rollback(); 
					resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
					resHeaderObj.setResponseMessage(Utilities.getMessage("HIBERNATE_SQL_QUERY_WRONG"));
					responseObj.setResponseHeader(resHeaderObj);
				}catch (ConstraintViolationException constraintException) {
					constraintException.printStackTrace();
					resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
					resHeaderObj.setResponseMessage(Utilities.getMessage("ASSET_ALREADY_EXIST"));
					responseObj.setResponseHeader(resHeaderObj);
				}catch (QueryTimeoutException timeOutException) {
					timeOutException.printStackTrace();
					if (transaction != null)
						transaction.rollback();
					resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
					resHeaderObj.setResponseMessage(Utilities.getMessage("HIBERNATE_QUERY_TIME_OUT"));
					responseObj.setResponseHeader(resHeaderObj);
				}catch (NumberFormatException numberFormatException) {
					numberFormatException.printStackTrace();
					if (transaction != null)
						transaction.rollback(); 
					resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
					resHeaderObj.setResponseMessage(Utilities.getMessage("HIBERNATE_QUERY_TIME_OUT"));
					responseObj.setResponseHeader(resHeaderObj);
				}catch (Exception e) {
					e.printStackTrace();
					if (transaction != null)
						transaction.rollback(); 
					resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
					resHeaderObj.setResponseMessage(Utilities.getMessage("RM_EXCEPTION"));
					responseObj.setResponseHeader(resHeaderObj);
				}finally{
					if (session != null)
						session.close();
				}
		return new Gson().toJson(responseObj);
	}

	@SuppressWarnings("unchecked")
	public String getFacilityMaster(FacilityMaster facilityMasterDetails) {

		CustomerDBDetails customerDBDetails = null;
		SessionFactory sessionFactory_customer = null;
		ResponseHeader obj_responseHeader = null;
		Session session=null;
		FacilityMaster responseObj = null;
		Gson gson = null;
		Query query=null;
		String strQry=null;
		SimpleDateFormat formatter=null;
		SimpleDateFormat timeFormatter=null;
		int totalRecords = 0;
		try{
			gson = new Gson();
			formatter=new SimpleDateFormat("dd/MM/yyyy");
			timeFormatter = new SimpleDateFormat("HH:mm:ss");
			responseObj = new FacilityMaster();
			obj_responseHeader = new ResponseHeader();
			customerDBDetails = new CustomerDBDetails();
			sessionFactory_customer = customerDBDetails.checkCustomerStatusWithToken(facilityMasterDetails.getRequestHeader().getCustomerId(), obj_responseHeader,facilityMasterDetails.getRequestHeader());
			if (sessionFactory_customer == null){
				obj_responseHeader .setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				obj_responseHeader .setResponseMessage(Utilities.getMessage("CUSTOMER_IDNOT_FOUND"));
				responseObj.setResponseHeader(obj_responseHeader);

				return gson.toJson(responseObj);
			}
			else{
				session=sessionFactory_customer.openSession();

				Set<String> locations=new HashSet<>();

				Query  query1=null;  
				if (facilityMasterDetails.getZone() != null && !facilityMasterDetails.getZone().isEmpty()) {
					String zonQry = "select zone.location from zone_details zone where zone.zone_Id ='"+facilityMasterDetails.getZone()+"'";
					query1 = session.createSQLQuery(zonQry);
					locations.addAll(query1.list());

				} 
				if (facilityMasterDetails.getLocationsList() != null && facilityMasterDetails.getLocationsList().isEmpty()){

					locations.addAll(facilityMasterDetails.getLocationsList());
				}

				strQry = "from FacilityMaster facility ";

			

				if(facilityMasterDetails.getSearchCriteria()!=null&&!facilityMasterDetails.getSearchCriteria().equals(""))
				{
					if (strQry.contains("where ")) {
						strQry+= 	" and  ( facility.roomNo like '%"+facilityMasterDetails.getSearchCriteria()+"%')";
					}
					else
					{
						strQry+= 	" where ( facility.roomNo like '%"+facilityMasterDetails.getSearchCriteria()+"%')";
					}
				}
				if(facilityMasterDetails.getLocation()!=null&&!facilityMasterDetails.getLocation().equals(""))
				{
					if (strQry.contains("where ")) {
						strQry+= 	" and facility.location like '%"+facilityMasterDetails.getLocation()+"'";
					}
					else
					{
						strQry+= 	" where facility.location like '%"+facilityMasterDetails.getLocation()+"'";
					}
				}
				if(facilityMasterDetails.getRoomNo()!=null&&!facilityMasterDetails.getRoomNo().equals(""))
				{
					if (strQry.contains("where ")) {
						strQry+= 	" and facility.roomNo like '%"+facilityMasterDetails.getRoomNo()+"'";
					}
					else
					{
						strQry+= 	" where facility.roomNo like '%"+facilityMasterDetails.getRoomNo()+"'";
					}
				}
				/*if(locations != null && !locations.isEmpty()){
					if (strQry.contains("where "))
						strQry+=" and facility.location in (:locationsList)";
					else
						strQry+=" where facility.location in (:locationsList)";
				}*/
				if(locations != null && !locations.isEmpty()){
				    StringBuilder locationLikeClause = new StringBuilder();
				    for (String loc : locations) {
				        if (locationLikeClause.length() > 0) {
				            locationLikeClause.append(" or ");
				        }
				        locationLikeClause.append("facility.location like '%").append(loc).append("%'");
				    }

				    if (strQry.contains("where ")) {
				        strQry += " and (" + locationLikeClause.toString() + ")";
				    } else {
				        strQry += " where (" + locationLikeClause.toString() + ")";
				    }
				}

				
				if (facilityMasterDetails.getStartDateStr() != null && !facilityMasterDetails.getStartDateStr().isEmpty()) {
					String startDate = DateTimeUtils.getDateStr(DateTimeUtils.getDateInFormat(facilityMasterDetails.getStartDateStr(),"dd/MM/yyyy"),"yyyy-MM-dd");
					if (strQry.contains("where ")) {
						strQry += " and   date(createdDate) >= '" + startDate + "' ";
					} else {
						strQry += " where date(createdDate) >= '" + startDate + "' ";

					}

				}

				if (facilityMasterDetails.getEndDateStr() != null && !facilityMasterDetails.getEndDateStr().isEmpty()) {
					String endDate = DateTimeUtils.getDateStr(DateTimeUtils.getDateInFormat(facilityMasterDetails.getEndDateStr(),"dd/MM/yyyy"),"yyyy-MM-dd");
					if (strQry.contains("where ")) {
						strQry += " and   date(createdDate) <= '" + endDate + "' "; 
					} else {
						strQry += " where date(createdDate) <= '" + endDate + "' ";

					}

				}

			//	totalRecords=((Long) session.createQuery("select count(*) from FacilityMaster ").uniqueResult()).intValue();
				totalRecords = ((Long) session.createQuery("select count(*) " + strQry).uniqueResult()).intValue();
				query=session.createQuery(strQry);

				int startIndex = facilityMasterDetails.getStartIndex() != null 
					    ? Integer.parseInt(facilityMasterDetails.getStartIndex()) 
					    : 0;
					query.setFirstResult(startIndex);

				if ("".equalsIgnoreCase(facilityMasterDetails.getMaxRecords()) || facilityMasterDetails.getMaxRecords() == null)
					query = query.setMaxResults(Constants.MAXRESULTS);
				else
					query = query.setMaxResults(Integer.parseInt(facilityMasterDetails.getMaxRecords()));
				List<FacilityMaster> facilityList=query.list();
				if (facilityList != null && facilityList.size() > 0) {
					for (FacilityMaster facilityObj : facilityList) {
						
						if(facilityObj.getCreatedDate()!=null)
							facilityObj.setCreatedDateStr(formatter.format(facilityObj.getCreatedDate()));

						if(facilityObj.getUpdatedDate()!=null)
							facilityObj.setUpdatedDateStr(formatter.format(facilityObj.getUpdatedDate()));
						
						if(facilityObj.getStartTime()!=null)
							facilityObj.setStartTimeStr(timeFormatter.format(facilityObj.getStartTime()));
						
						if(facilityObj.getEndTime()!=null)
							facilityObj.setEndTimeStr(timeFormatter.format(facilityObj.getEndTime()));
						
						
						String sqlQryForChild = " from FacilityMasterChild child where child.roomNo='" + facilityObj.getRoomNo() + "' ";
						Query qryDetailsChild = session.createQuery(sqlQryForChild);
						List<FacilityMasterChild> ChildsList = qryDetailsChild.list();
					
						if (ChildsList != null) {

							for (FacilityMasterChild childsObj : ChildsList) {
								if(childsObj.getServiceDuration()!=null)
									childsObj.setServiceDurationStr(timeFormatter.format(childsObj.getServiceDuration()));
							}

						}
						
						    facilityObj.setFacilityMasterChild(ChildsList);

					}

					obj_responseHeader.setResponseCode(Utilities.getMessage("RC_SUCCESS"));
					obj_responseHeader.setResponseMessage(Utilities.getMessage("RM_SUCCESS"));
					responseObj.setResponseHeader(obj_responseHeader);
					responseObj.setFacilityMasterList(facilityList);
					responseObj.setTotalRecords(totalRecords);

				}
			}
		}
		catch (JDBCConnectionException jdbcException) {
			jdbcException.printStackTrace();
			obj_responseHeader.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
			obj_responseHeader.setResponseMessage(Utilities.getMessage("HIBERNATE_DATABASE_CONNECTION_PROBLEM"));
			responseObj.setResponseHeader(obj_responseHeader );
			return JSONConversion.jsonCoversion(responseObj);
		} catch (SQLGrammarException grammerException) {
			grammerException.printStackTrace();
			obj_responseHeader.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
			obj_responseHeader.setResponseMessage(Utilities.getMessage("HIBERNATE_SQL_QUERY_WRONG"));
			responseObj.setResponseHeader(obj_responseHeader );
			return JSONConversion.jsonCoversion(responseObj);
		} catch (ConstraintViolationException constraintException) {
			constraintException.printStackTrace();
			obj_responseHeader.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
			obj_responseHeader.setResponseMessage(Utilities.getMessage("HIBERNATE_CONSTRAINT_VIOLATION"));
			responseObj.setResponseHeader(obj_responseHeader );
			return JSONConversion.jsonCoversion(responseObj);
		} catch (QueryTimeoutException timeOutException) {
			timeOutException.printStackTrace();
			obj_responseHeader.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
			obj_responseHeader.setResponseMessage(Utilities.getMessage("HIBERNATE_QUERY_TIME_OUT"));
			responseObj.setResponseHeader(obj_responseHeader );
			return JSONConversion.jsonCoversion(responseObj);
		} catch (NumberFormatException numberFormatException) {
			numberFormatException.printStackTrace();
			obj_responseHeader.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
			obj_responseHeader.setResponseMessage(Utilities.getMessage("EXCEPTION_NUMBER_FORMATTE"));
			responseObj.setResponseHeader(obj_responseHeader );
			return JSONConversion.jsonCoversion(responseObj);
		} catch (NullPointerException nullPointerException) {
			nullPointerException.printStackTrace();
			obj_responseHeader.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
			obj_responseHeader.setResponseMessage(Utilities.getMessage("EXCEPTION_NULLPOINTER"));
			responseObj.setResponseHeader(obj_responseHeader );
			return JSONConversion.jsonCoversion(responseObj);
		} catch(Exception e){
			e.printStackTrace();
			obj_responseHeader.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
			obj_responseHeader.setResponseMessage(Utilities.getMessage("RM_EXCEPTION"));
			responseObj.setResponseHeader(obj_responseHeader );
			return JSONConversion.jsonCoversion(responseObj);
		}
		finally{
			 if(session != null) {
			        session.close();
			    }
		}
		return JSONConversion.jsonCoversion(responseObj);
	}

	public String deleteFacilityMaster(FacilityMaster facilityMasterDetails) {
		FacilityMaster responseObj=null;
		ResponseHeader resHeaderObj=null;
		CustomerDBDetails customerDBDetails=null;
		SessionFactory sessionFactory = null;
		Session session=null;
		Transaction transaction=null;
		String customerId=null;
		try{
			customerId=facilityMasterDetails.getRequestHeader().getCustomerId();
			responseObj = new FacilityMaster();
			resHeaderObj = new ResponseHeader();
			customerDBDetails = new CustomerDBDetails();
			sessionFactory = customerDBDetails.checkCustomerStatusWithToken(customerId,resHeaderObj, facilityMasterDetails.getRequestHeader()); 
			if(sessionFactory!=null){
				session = sessionFactory.openSession();
				transaction = session.beginTransaction();	
				session.delete(facilityMasterDetails);
				
				Query delFacilityMasterChild = session.createQuery("delete from FacilityMasterChild where roomNo = :roomNo");
				delFacilityMasterChild.setParameter("roomNo", facilityMasterDetails.getFacilityId());
				delFacilityMasterChild.executeUpdate();

				transaction.commit();

				resHeaderObj.setResponseCode(Utilities.getMessage("RC_SUCCESS"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("RM_SUCCESS"));
				responseObj.setResponseHeader(resHeaderObj);
			}else{
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("CUSTOMER_IDNOT_FOUND"));
				responseObj.setResponseHeader(resHeaderObj);
			}}catch (JDBCConnectionException jdbcException) {
				jdbcException.printStackTrace();
				if (transaction != null)
					transaction.rollback(); 
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("HIBERNATE_DATABASE_CONNECTION_PROBLEM"));
			}catch (SQLGrammarException grammerException) {
				grammerException.printStackTrace();
				transaction.rollback(); 
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("HIBERNATE_SQL_QUERY_WRONG"));
				responseObj.setResponseHeader(resHeaderObj);
			}catch (ConstraintViolationException constraintException) {
				constraintException.printStackTrace();
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("RM_SUCCESS_NO_RECORDS"));
				responseObj.setResponseHeader(resHeaderObj);
			}catch (QueryTimeoutException timeOutException) {
				timeOutException.printStackTrace();
				if (transaction != null)
					transaction.rollback(); 
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("HIBERNATE_QUERY_TIME_OUT"));
				responseObj.setResponseHeader(resHeaderObj);
			}catch (NumberFormatException numberFormatException) {
				numberFormatException.printStackTrace();
				if (transaction != null)
					transaction.rollback();
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("HIBERNATE_QUERY_TIME_OUT"));
				responseObj.setResponseHeader(resHeaderObj);
			}catch (Exception e) {
				e.printStackTrace();
				if (transaction != null)
					transaction.rollback(); 
				resHeaderObj.setResponseCode(Utilities.getMessage("RC_EXCEPTION"));
				resHeaderObj.setResponseMessage(Utilities.getMessage("RM_EXCEPTION"));
				responseObj.setResponseHeader(resHeaderObj);
			}finally{
				if (session != null)
					session.close();
			}
		return new Gson().toJson(responseObj);
	}

}

package com.ascendcorp.exam.service.impl;

import com.ascendcorp.exam.model.dto.inquiry.InquiryServiceResultDTO;
import com.ascendcorp.exam.model.dto.inquiry.response.TransferResponse;
import com.ascendcorp.exam.model.dto.inquiry.request.InquiryRequest;
import com.ascendcorp.exam.proxy.BankProxyGateway;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.server.WebServerException;
import org.springframework.stereotype.Service;

@Service
public class InquiryServiceImpl {

    @Autowired
    private BankProxyGateway bankProxyGateway;

    final static Logger log = Logger.getLogger(InquiryServiceImpl.class);

    public InquiryServiceResultDTO inquiry(InquiryRequest inquiryRequest)
    {
        InquiryServiceResultDTO respDTO = new InquiryServiceResultDTO();

        try
        {
            validateInquiryRequest(inquiryRequest);

            log.info("call bank web service");
            TransferResponse response = bankProxyGateway.requestTransfer(inquiryRequest);

            log.info("check bank response code");
            if (response != null) {
                processBankResponse(response, respDTO);
            } else {
                throw new Exception("Unable to inquiry from service.");
            }

        }catch(NullPointerException ne)
        {
            log.error("Validation failed: " + ne.getMessage());
            respDTO.setReasonCode("500");
            respDTO.setReasonDesc(ne.getMessage());
        }catch(WebServerException r)
        {
            handleWebServerException(r, respDTO);
        }
        catch(Exception e)
        {
            log.error("inquiry exception", e);
            respDTO.setReasonCode("504");
            respDTO.setReasonDesc("Internal Application Error");
        }
        return respDTO;
    }

    private void validateInquiryRequest(InquiryRequest inquiryRequest)
    {
        log.info("validate request parameters.");
        if(inquiryRequest.getTransactionId() == null) {
            log.info("Transaction id is required!");
            throw new NullPointerException("Transaction id is required!");
        }
        if(inquiryRequest.getTranDateTime() == null) {
            log.info("Transaction DateTime is required!");
            throw new NullPointerException("Transaction DateTime is required!");
        }
        if(inquiryRequest.getChannel() == null) {
            log.info("Channel is required!");
            throw new NullPointerException("Channel is required!");
        }
        if(inquiryRequest.getBankCode() == null || inquiryRequest.getBankCode().equalsIgnoreCase("")) {
            log.info("Bank Code is required!");
            throw new NullPointerException("Bank Code is required!");
        }
        if(inquiryRequest.getBankNumber() == null || inquiryRequest.getBankNumber().equalsIgnoreCase("")) {
            log.info("Bank Number is required!");
            throw new NullPointerException("Bank Number is required!");
        }
        if(inquiryRequest.getAmount() <= 0) {
            log.info("Amount must more than zero!");
            throw new NullPointerException("Amount must more than zero!");
        }
    }

    private void processBankResponse(TransferResponse response, InquiryServiceResultDTO dto) throws Exception {
        log.debug("found response code");
        dto.setRef_no1(response.getReferenceCode1());
        dto.setRef_no2(response.getReferenceCode2());
        dto.setAmount(response.getBalance());
        dto.setTranID(response.getBankTransactionID());

        String responseCode = response.getResponseCode();
        String description = response.getDescription();

        switch (responseCode.toLowerCase()){
            case "approved":
                dto.setReasonCode("200");
                dto.setReasonDesc(description);
                dto.setAccountName(description);
                break;
                case "invalid_data":
                    handleInvalidData(description, dto);
                    break;
                    case "transaction_error":
                        handleTransactionError(description, dto);
                        break;
                        case "unknown":
                            handleUnknown(description, dto);
                            break;
                            default:
                                throw new Exception("Unsupported Error Reason Code");

        }
    }

    private void handleInvalidData(String desc, InquiryServiceResultDTO dto) {
        if (desc != null) {
            String[] respDesc = desc.split(":");
            if (respDesc.length >= 3) {
                dto.setReasonCode(respDesc[1]);
                dto.setReasonDesc(respDesc[2]);
            } else {
                dto.setReasonCode("400");
                dto.setReasonDesc("General Invalid Data");
            }
        } else {
            dto.setReasonCode("400");
            dto.setReasonDesc("General Invalid Data");
        }
    }

    private void handleTransactionError(String desc, InquiryServiceResultDTO dto) {
        if (desc != null) {
            String[] respDesc = desc.split(":");
            if (respDesc.length >= 2) {
                String subIdx1 = respDesc[0];
                String subIdx2 = respDesc[1];
                if ("98".equalsIgnoreCase(subIdx1)) {
                    dto.setReasonCode(subIdx1);
                    dto.setReasonDesc(subIdx2);
                } else if (respDesc.length >= 3) {
                    log.info("index[0] : " + respDesc[2]);
                    dto.setReasonCode(subIdx2);
                    dto.setReasonDesc(respDesc[2]);
                } else {
                    dto.setReasonCode(subIdx1);
                    dto.setReasonDesc(subIdx2);
                }
            } else {
                dto.setReasonCode("500");
                dto.setReasonDesc("General Transaction Error");
            }
        } else {
            dto.setReasonCode("500");
            dto.setReasonDesc("General Transaction Error");
        }
    }

    private void handleUnknown(String desc, InquiryServiceResultDTO dto) {
        if (desc != null) {
            String[] respDesc = desc.split(":");
            if (respDesc.length >= 2) {
                dto.setReasonCode(respDesc[0]);
                String reasonDesc = respDesc[1].trim();
                dto.setReasonDesc(reasonDesc.isEmpty() ? "General Invalid Data" : reasonDesc);
            } else {
                dto.setReasonCode("501");
                dto.setReasonDesc("General Invalid Data");
            }
        } else {
            dto.setReasonCode("501");
            dto.setReasonDesc("General Invalid Data");
        }
    }

    private void handleWebServerException(WebServerException ex, InquiryServiceResultDTO dto) {
        String message = ex.getMessage();
        if (message != null &&
                (message.contains("SocketTimeoutException") || message.contains("Connection timed out"))) {
            dto.setReasonCode("503");
            dto.setReasonDesc("Error timeout");
        } else {
            dto.setReasonCode("504");
            dto.setReasonDesc("Internal Application Error");
        }
    }
}
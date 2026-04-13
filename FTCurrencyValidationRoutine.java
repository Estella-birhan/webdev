package com.company.t24.ft;

import com.temenos.api.TString;
import com.temenos.t24.api.complex.eb.templatehook.TransactionContext;
import com.temenos.t24.api.hook.system.RecordLifecycle;
import com.temenos.t24.api.records.fundstransfer.FundsTransferRecord;
import com.temenos.t24.api.system.T24Exception;
import com.temenos.t24.api.system.TValidationResponse;

/**
 * T24 (TAFJ) validation hook for FT where debit and credit currencies must match.
 *
 * Attach this class to the FUNDS.TRANSFER VERSION as a validation routine (R24 hook).
 */
public class FTCurrencyValidationRoutine extends RecordLifecycle {

    @Override
    public TValidationResponse validateRecord(String application,
                                              String recordId,
                                              com.temenos.t24.api.system.TStructure currentRecord,
                                              com.temenos.t24.api.system.TStructure unauthorisedRecord,
                                              com.temenos.t24.api.system.TStructure liveRecord,
                                              TransactionContext transactionContext) {

        TValidationResponse response = new TValidationResponse();

        try {
            FundsTransferRecord ftRecord = new FundsTransferRecord(currentRecord);

            String debitCurrency = safe(ftRecord.getDebitCurrency().getValue());
            String creditCurrency = safe(ftRecord.getCreditCurrency().getValue());

            // Only validate when both currencies are present.
            if (!debitCurrency.isEmpty() && !creditCurrency.isEmpty()) {
                if (!debitCurrency.equalsIgnoreCase(creditCurrency)) {
                    response.setFieldError("DEBIT.CURRENCY",
                            "FT-CCY-MISMATCH",
                            "Debit currency and credit currency must be the same for FT transactions.");

                    response.setFieldError("CREDIT.CURRENCY",
                            "FT-CCY-MISMATCH",
                            "Credit currency must match debit currency.");
                }
            }

        } catch (T24Exception e) {
            // Defensive error in case record parsing fails.
            response.setGlobalError("FT-CCY-VALIDATION-ERR",
                    "Unable to validate debit/credit currencies: " + e.getMessage());
        }

        return response;
    }

    private String safe(TString value) {
        return value == null ? "" : value.toString().trim();
    }
}

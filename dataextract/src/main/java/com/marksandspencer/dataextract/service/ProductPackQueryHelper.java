package com.marksandspencer.dataextract.service;

public class ProductPackQueryHelper {

    public String getQueryForAllProductPacks() {
        String dbQuery = "{'$project':{'_id':0,'packID':'$_id','productId':1,'tradeItemFormat':1,"
                + "'quantityUnits':1,'packVersion':1,'lastUpdatedSource':{ '$cond': { if:  "
                + "{ '$not':['$lastUpdatedSource']} , then: '$$REMOVE', "
                + "else: { $dateToString: { format: '%Y-%m-%dT%H:%M:%SZ', date: '$lastUpdatedSource' } } }}}}";
        return dbQuery;
    }

}

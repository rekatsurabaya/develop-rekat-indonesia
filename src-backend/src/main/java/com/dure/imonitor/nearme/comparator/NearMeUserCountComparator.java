package com.dure.imonitor.nearme.comparator;

import java.util.Comparator;

import com.dure.imonitor.nearme.response.GetNearmeWiseCasesCountResponse;

public class NearMeUserCountComparator implements Comparator<GetNearmeWiseCasesCountResponse> {

    @Override
	public int compare(GetNearmeWiseCasesCountResponse a, GetNearmeWiseCasesCountResponse b)
    {
 
        return b.getCountofPeopleReported() - a.getCountofPeopleReported();
    }
}

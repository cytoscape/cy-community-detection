package org.cytoscape.app.communitydetection.termmap;

import org.cytoscape.app.communitydetection.util.AppUtils;
import org.cytoscape.model.CyNetwork;
import org.cytoscape.model.CyNode;
import org.cytoscape.model.NetworkTestSupport;

import static org.junit.Assert.*;
import org.junit.Test;

public class TermMappingCallableTest {
	
	private NetworkTestSupport _nts = new NetworkTestSupport();
	
	@Test
	public void testGetMemberListSize(){
		CyNetwork network = _nts.getNetwork();
		CyNode node = network.addNode();
		TermMappingCallable callable = new TermMappingCallable(network, null, null, node);
		
		// no CD_MemberList_Size column
		assertEquals(3, callable.getMemberListSize("A B C"));
		assertEquals(0, callable.getMemberListSize(""));
		assertEquals(0, callable.getMemberListSize(null));
		
		// column without a value
		network.getDefaultNodeTable().createColumn(AppUtils.COLUMN_CD_MEMBER_LIST_SIZE,
				Integer.class, false);
		assertEquals(3, callable.getMemberListSize("A B C"));
		
		network.getRow(node).set(AppUtils.COLUMN_CD_MEMBER_LIST_SIZE, 5);
		assertEquals(5, callable.getMemberListSize("A B C"));
	}
}

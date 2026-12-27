package org.cytoscape.app.communitydetection.util;

import java.util.Arrays;
import org.cytoscape.model.CyColumn;
import org.cytoscape.model.CyNetwork;
import org.cytoscape.model.CyNode;
import org.cytoscape.model.NetworkTestSupport;
import org.junit.Test;
import static org.junit.Assert.*;
import org.ndexbio.communitydetection.rest.model.exceptions.CommunityDetectionException;

/**
 *
 * @author churas
 */
public class CyNetworkUtilTest {
	private NetworkTestSupport _nts = new NetworkTestSupport();
	
	@Test
	public void testCreateTableColumnNullParameters(){
		CyNetworkUtil util = new CyNetworkUtil();
		
		try {
			util.createTableColumn(null, "foo", Integer.class, false, 0);
		} catch(CommunityDetectionException cde){
			assertEquals("table is null", cde.getMessage());
		}
		CyNetwork network = _nts.getNetwork();
		try {
			util.createTableColumn(network.getDefaultNodeTable(),
					null, Integer.class, false, 0);
		} catch(CommunityDetectionException cde){
			assertEquals("column name is null", cde.getMessage());
		}
		
		try {
			util.createTableColumn(network.getDefaultNodeTable(),
					"hi", null, false, 0);
		} catch(CommunityDetectionException cde){
			assertEquals("type is null", cde.getMessage());
		}
		

	}
	
	@Test
	public void testCreateTableValid() throws CommunityDetectionException {
		CyNetwork network = _nts.getNetwork();
		CyNetworkUtil util = new CyNetworkUtil();
		util.createTableColumn(network.getDefaultNetworkTable(), "foo", Integer.class, false, 5);
		
		CyColumn col = network.getDefaultNetworkTable().getColumn("foo");
		assertEquals(5, col.getDefaultValue());
		assertFalse(col.isImmutable());
		assertEquals(Integer.class, col.getType());
		
		util.createTableColumn(network.getDefaultNetworkTable(), "foo", Integer.class, false, 6);
		assertEquals(5, col.getDefaultValue());
		assertFalse(col.isImmutable());
		assertEquals(Integer.class, col.getType());
	}
	
	@Test
	public void testupdateHierarchySUIDWithNullArgs(){
		CyNetworkUtil util = new CyNetworkUtil();
		try {
			util.updateHierarchySUID(null, null);
			fail("Expected CommunityDetectionException");
		} catch(CommunityDetectionException cde){
			assertEquals("hierarchy network is null", cde.getMessage());
		}
		CyNetwork network = _nts.getNetwork();
		try {
			util.updateHierarchySUID(network, null);
			fail("Expected CommunityDetectionException");
		} catch(CommunityDetectionException cde){
			assertEquals("parent network is null", cde.getMessage());
		}
	}
	
	@Test
	public void testupdateHierarchySUID() throws CommunityDetectionException {
		CyNetworkUtil util = new CyNetworkUtil();
		
		CyNetwork parentNetwork = _nts.getNetwork();
		CyNetwork hierNetwork = _nts.getNetwork();	
		util.createTableColumn(hierNetwork.getDefaultNetworkTable(),
				AppUtils.COLUMN_CD_ORIGINAL_NETWORK, Long.class, false, 0L);
		util.updateHierarchySUID(hierNetwork, parentNetwork);
		Long val = hierNetwork.getRow(hierNetwork).get(AppUtils.COLUMN_CD_ORIGINAL_NETWORK,
				Long.class);
		assertEquals(val, parentNetwork.getSUID());
	}
	
	
	
	@Test
	public void testGetMemberListForNodeJoinsSplitNames() throws Exception {
		CyNetworkUtil util = new CyNetworkUtil();
		CyNetwork parent = _nts.getNetwork();
		for (String name : new String[]{"New", "York", "New York", "New York City", "1,2-DCE", "TP53"}){
			parent.getRow(parent.addNode()).set(CyNetwork.NAME, name);
		}
		CyNetwork hierarchy = _nts.getNetwork();
		util.createTableColumn(hierarchy.getDefaultNodeTable(),
				AppUtils.COLUMN_CD_MEMBER_LIST, String.class, false, null);
		CyNode node = hierarchy.addNode();
		
		hierarchy.getRow(node).set(AppUtils.COLUMN_CD_MEMBER_LIST,
				"1,2-DCE New York New York City TP53 gone");
		assertEquals(Arrays.asList("1,2-DCE", "New York", "New York City", "TP53", "gone"),
				util.getMemberListForNode(hierarchy, node, parent));
		
		// CD_MemberList_Size tells if the names were split
		util.createTableColumn(hierarchy.getDefaultNodeTable(),
				AppUtils.COLUMN_CD_MEMBER_LIST_SIZE, Integer.class, false, 0);
		hierarchy.getRow(node).set(AppUtils.COLUMN_CD_MEMBER_LIST, "New York");
		hierarchy.getRow(node).set(AppUtils.COLUMN_CD_MEMBER_LIST_SIZE, 2);
		assertEquals(Arrays.asList("New", "York"),
				util.getMemberListForNode(hierarchy, node, parent));
		
		hierarchy.getRow(node).set(AppUtils.COLUMN_CD_MEMBER_LIST_SIZE, 1);
		assertEquals(Arrays.asList("New York"),
				util.getMemberListForNode(hierarchy, node, parent));
	}
}

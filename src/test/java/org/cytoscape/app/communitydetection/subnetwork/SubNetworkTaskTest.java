package org.cytoscape.app.communitydetection.subnetwork;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import org.cytoscape.app.communitydetection.util.AppUtils;
import org.cytoscape.model.CyEdge;
import org.cytoscape.model.CyNetwork;
import org.cytoscape.model.CyNetworkManager;
import org.cytoscape.model.CyNode;
import org.cytoscape.model.NetworkTestSupport;
import org.cytoscape.session.CyNetworkNaming;
import org.cytoscape.view.layout.CyLayoutAlgorithm;
import org.cytoscape.view.layout.CyLayoutAlgorithmManager;
import org.cytoscape.view.model.CyNetworkViewFactory;
import org.cytoscape.view.model.CyNetworkViewManager;
import org.cytoscape.view.vizmap.VisualMappingManager;
import org.cytoscape.view.vizmap.VisualStyle;
import org.cytoscape.work.SynchronousTaskManager;
import org.cytoscape.work.TaskMonitor;

import static org.junit.Assert.*;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

public class SubNetworkTaskTest {
	
	private NetworkTestSupport _nts = new NetworkTestSupport();
	
	@Test
	public void testRunWithSpacesInNodeNames() throws Exception {
		CyNetwork parentNetwork = _nts.getNetwork();
		CyNode newYork = addNode(parentNetwork, "New York");
		CyNode paris = addNode(parentNetwork, "Paris");
		CyNode york = addNode(parentNetwork, "York");
		CyEdge edge = parentNetwork.addEdge(newYork, paris, false);
		parentNetwork.addEdge(york, paris, false);
		
		CyNetwork hierarchyNetwork = _nts.getNetwork();
		hierarchyNetwork.getDefaultNodeTable().createColumn(AppUtils.COLUMN_CD_MEMBER_LIST,
				String.class, false);
		CyNode cluster = addNode(hierarchyNetwork, "C1");
		hierarchyNetwork.getRow(cluster).set(AppUtils.COLUMN_CD_MEMBER_LIST, "New York Paris");
		hierarchyNetwork.getRow(cluster).set(CyNetwork.SELECTED, true);
		
		CyNetworkManager networkManager = mock(CyNetworkManager.class);
		CyNetworkViewManager viewManager = mock(CyNetworkViewManager.class);
		when(viewManager.getNetworkViews(parentNetwork)).thenReturn(Collections.emptySet());
		VisualMappingManager mappingManager = mock(VisualMappingManager.class);
		when(mappingManager.getVisualStyle(null)).thenReturn(mock(VisualStyle.class));
		CyLayoutAlgorithmManager layoutManager = mock(CyLayoutAlgorithmManager.class);
		when(layoutManager.getDefaultLayout()).thenReturn(mock(CyLayoutAlgorithm.class));
		
		SubNetworkTask task = new SubNetworkTask(_nts.getRootNetworkFactory(), networkManager,
				viewManager, mock(CyNetworkViewFactory.class), mappingManager, layoutManager,
				mock(SynchronousTaskManager.class), mock(CyNetworkNaming.class),
				hierarchyNetwork, parentNetwork);
		task.run(mock(TaskMonitor.class));
		
		ArgumentCaptor<CyNetwork> network = ArgumentCaptor.forClass(CyNetwork.class);
		verify(networkManager).addNetwork(network.capture());
		Set<CyNode> expected = new HashSet<>(Arrays.asList(newYork, paris));
		assertEquals(expected, new HashSet<>(network.getValue().getNodeList()));
		assertEquals(Arrays.asList(edge), network.getValue().getEdgeList());
	}
	
	private CyNode addNode(CyNetwork network, String name){
		CyNode node = network.addNode();
		network.getRow(node).set(CyNetwork.NAME, name);
		return node;
	}
}

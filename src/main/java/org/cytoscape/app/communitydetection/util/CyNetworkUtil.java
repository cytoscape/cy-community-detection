package org.cytoscape.app.communitydetection.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.cytoscape.model.CyNetwork;
import org.cytoscape.model.CyNode;
import org.cytoscape.model.CyTable;
import org.ndexbio.communitydetection.rest.model.exceptions.CommunityDetectionException;


/**
 * Contains utility methods to interact with {@link org.cytoscape.model.CyNetwork}
 * objects
 * @author churas
 */
public class CyNetworkUtil {

	/**
	 * Creates column in table passed in if it does <b>NOT</b> already exist
	 * @param <T> type of column
	 * @param table where column will be added to
	 * @param colName name of column
	 * @param type column type
	 * @param isImmutable denotes if values in new column can be changed
	 * @param defaultValue the default values for cells in new column
	 * @throws CommunityDetectionException if table or column name is {@code null}
	 */
	public <T> void createTableColumn(CyTable table,
			String colName, Class<? extends T> type, boolean isImmutable,
			T defaultValue) throws CommunityDetectionException {
		createTableColumn(table, null, colName,type, isImmutable,
				         defaultValue);
	}
	
	/**
	 * Creates column in table passed in if it does <b>NOT</b> already exist
	 * @param <T> type of column
	 * @param table where column will be added to
	 * @param nameSpace namespace for column
	 * @param colName name of column
	 * @param type column type
	 * @param isImmutable denotes if values in new column can be changed
	 * @param defaultValue the default values for cells in new column
	 * @throws CommunityDetectionException if table or column name is {@code null}
	 */
	public <T> void createTableColumn(CyTable table, String nameSpace,
			String colName, Class<? extends T> type, boolean isImmutable,
			T defaultValue) throws CommunityDetectionException {
		if (table == null){
			throw new CommunityDetectionException("table is null");
		}
		if (colName == null){
			throw new CommunityDetectionException("column name is null");
		}
		if (type == null){
			throw new CommunityDetectionException("type is null");
		}
		
		if (table.getColumn(nameSpace, colName) == null) {
			table.createColumn(nameSpace, colName, type, isImmutable, defaultValue);
		}
	}
	
	/**
	 * Updates 
	 * {@link org.cytoscape.app.communitydetection.util.AppUtils#COLUMN_CD_ORIGINAL_NETWORK}
	 * network attribute in {@code hierarchyNetwork} with SUID of
	 * {@code selectedParentNetwork}
	 * 
	 * @param hierarchyNetwork hierarchy network to update
	 * @param selectedParentNetwork parent network
	 */
	public void updateHierarchySUID(CyNetwork hierarchyNetwork,
			CyNetwork selectedParentNetwork) throws CommunityDetectionException {
		if (hierarchyNetwork == null){
			throw new CommunityDetectionException("hierarchy network is null");
		}
		if (selectedParentNetwork == null){
			throw new CommunityDetectionException("parent network is null");
		}
		hierarchyNetwork.getRow(hierarchyNetwork).set(AppUtils.COLUMN_CD_ORIGINAL_NETWORK,
				selectedParentNetwork.getSUID());
	}
	
	/**
	 * This method extracts the list of node names from the 
	 * AppUtils.COLUMN_CD_MEMBER_LIST column for the selected node. This is
	 * assumed to be a string that has AppUtils.CD_MEMBER_LIST_DELIMITER as
	 * a delimiter
	 * 
	 * @param hierarchyNetwork The hierarchy network
	 * @param selectedNode The node to examine
	 * @return List of node members for selected node
	 * @throws Exception 
	 * @throws CommunityDetectionException if hierarchy, or node is {@code null}
	 */
	public List<String> getMemberListForNode(CyNetwork hierarchyNetwork,
			CyNode selectedNode) throws Exception {
		if (hierarchyNetwork == null){
			throw new CommunityDetectionException("hierarchy network is null");
		}
		if (selectedNode == null){
			throw new CommunityDetectionException("selected node is null");
		}
		
		return Arrays.asList(hierarchyNetwork.getRow(selectedNode)
				.get(AppUtils.COLUMN_CD_MEMBER_LIST, String.class).split(AppUtils.CD_MEMBER_LIST_DELIMITER));
	}
	
	/**
	 * Same as {@link #getMemberListForNode(CyNetwork, CyNode)}, but also finds
	 * names that contain AppUtils.CD_MEMBER_LIST_DELIMITER characters, for
	 * example {@code New York}. These names are split in the
	 * AppUtils.COLUMN_CD_MEMBER_LIST column, so their parts are joined again if
	 * they match the name of a node in {@code parentNetwork}. If several names
	 * match, the longest one is used.
	 * 
	 * @param hierarchyNetwork The hierarchy network
	 * @param selectedNode The node to examine
	 * @param parentNetwork The network the members belong to
	 * @return List of node members for selected node
	 * @throws Exception 
	 * @throws CommunityDetectionException if hierarchy, node, or parent is {@code null}
	 */
	public List<String> getMemberListForNode(CyNetwork hierarchyNetwork,
			CyNode selectedNode, CyNetwork parentNetwork) throws Exception {
		if (parentNetwork == null){
			throw new CommunityDetectionException("parent network is null");
		}
		List<String> parts = getMemberListForNode(hierarchyNetwork, selectedNode);
		
		Integer size = hierarchyNetwork.getRow(selectedNode)
				.get(AppUtils.COLUMN_CD_MEMBER_LIST_SIZE, Integer.class);
		if (size != null && size == parts.size()){
			// no name was split
			return parts;
		}
		
		// names that would be split, by their first part
		Map<String, List<String>> splitNames = new HashMap<>();
		for (CyNode node : parentNetwork.getNodeList()){
			String name = parentNetwork.getRow(node).get(CyNetwork.NAME, String.class);
			if (name == null){
				continue;
			}
			String[] nameParts = name.trim().split(AppUtils.CD_MEMBER_LIST_DELIMITER);
			if (nameParts.length > 1){
				splitNames.computeIfAbsent(nameParts[0], k -> new ArrayList<>()).add(name);
			}
		}
		
		List<String> members = new ArrayList<>();
		int index = 0;
		while (index < parts.size()){
			String member = parts.get(index);
			int numParts = 1;
			for (String name : splitNames.getOrDefault(member, new ArrayList<>())){
				List<String> nameParts = Arrays.asList(name.trim().split(AppUtils.CD_MEMBER_LIST_DELIMITER));
				int end = index + nameParts.size();
				if (nameParts.size() > numParts && end <= parts.size()
						&& parts.subList(index, end).equals(nameParts)){
					member = name;
					numParts = nameParts.size();
				}
			}
			members.add(member);
			index += numParts;
		}
		return members;
	}
	
	public CyNode getNodeMatchingName(CyNetwork network, final String name){
		for (CyNode node : network.getNodeList()){
			if (name.equals(network.getRow(node).get(CyNetwork.NAME, String.class))){
				return node;
			}
		}
		return null;
	}
}

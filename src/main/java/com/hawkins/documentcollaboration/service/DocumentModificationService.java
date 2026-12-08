package com.hawkins.documentcollaboration.service;

import com.hawkins.documentcollaboration.domain.Change;
import com.hawkins.documentcollaboration.domain.DocumentChange;
import com.hawkins.documentcollaboration.domain.DocumentContext;
import com.hawkins.documentcollaboration.repository.DocumentRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DocumentModificationService
{
	private final DocumentRepository documentRepository;
	
	public DocumentModificationService(DocumentRepository documentRepository)
	{
		this.documentRepository = documentRepository;
	}
	
	public void addChangeToDocument(Change change)
	{
		DocumentContext documentContext = documentRepository.findDocument();
		Map<String, List<Change>> temporaryChanges = documentContext.getTemporaryChanges();
		List<Change> changesForElement = temporaryChanges.get(change.getElementId());
		
		if (changesForElement == null)
		{
			changesForElement = new ArrayList<>();
		}
		
		changesForElement.add(change);
		temporaryChanges.put(change.getElementId(), changesForElement);
	}
	
	public List<DocumentChange> applyDocumentChanges()
	{
		DocumentContext documentContext = documentRepository.findDocument();
		
		List<DocumentChange> changes = applyChanges(documentContext);
		documentRepository.saveDocument(documentContext);
		
		return changes;
	}
	
	private List<DocumentChange> applyChanges(DocumentContext context)
	{
		List<DocumentChange> documentChanges = new ArrayList<>();
		
		Set<String> changedIds = new HashSet<>();
		context.getTemporaryChanges().forEach((elementId, changes) ->
								 {
									 // current location does not already exist, initialize it
									 context.getDocument().getElementIdValueMap().putIfAbsent(elementId, "");
									 
									 changes.forEach(change -> processChange(context, change));
			
									 changedIds.add(elementId);
								 });
		
		addChanges(context.getDocument().getElementIdValueMap(), documentChanges, changedIds);
		
		context.getTemporaryChanges().clear();
		
		return documentChanges;
	}
	
	// TODO - can get quite buggy with collaboration. Look into it
	private void processChange(DocumentContext context, Change change)
	{
		String currentValueAtElement = context.getDocument().getElementIdValueMap().get(change.getElementId());
		
		// single character
		if (change.getKey().length() == 1)
		{
			// TODO - lots of incorrect substrings when collaboratively editing. May have to save state per client, but that could get messy
			String updatedValue =
					currentValueAtElement.substring(0, change.getSelectionStartIndex()) + // TODO - client B still has index of 0 instead of what's on client A's machine
					change.getKey() +
					currentValueAtElement.substring(change.getSelectionEndIndex());
			context.getDocument().getElementIdValueMap().put(change.getElementId(), updatedValue);
			
		} else if ("Backspace".equals(change.getKey()))
		{
			int selectionStartIndex = change.getSelectionStartIndex() != 0 ? change.getSelectionStartIndex() : 0;
			int selectionEndIndex = change.getSelectionEndIndex() != 0 ? change.getSelectionEndIndex() : 0;
			String updatedValue = currentValueAtElement.substring(0, selectionStartIndex) + currentValueAtElement.substring(selectionEndIndex);
			context.getDocument().getElementIdValueMap().put(change.getElementId(), updatedValue);
		} else // TODO - special characters? Should be ignored by frontend, but still. Gotta validate
		{
			System.out.println("DOING NOTHING - ");
			System.out.println("Element id: " + change.getElementId());
			System.out.println("Key: " + change.getKey());
			System.out.println("Index range: " + change.getSelectionStartIndex() + " - " + change.getSelectionEndIndex());
		}
		
		
		// if key is character or symbol, add it
		// if key is backspace, remove character at index
	}
	
	private void addChanges(Map<String, String> documentValues, List<DocumentChange> documentChanges, Set<String> changedIds)
	{
		changedIds.forEach(elementId ->
						   {
							   DocumentChange documentChange = new DocumentChange();
							   documentChange.setElementId(elementId);
							   documentChange.setNewValue(documentValues.get(elementId));
							   documentChanges.add(documentChange);
						   });
	}
}
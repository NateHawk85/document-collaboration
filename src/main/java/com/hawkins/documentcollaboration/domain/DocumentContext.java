package com.hawkins.documentcollaboration.domain;

import java.util.*;
import java.util.stream.Collectors;

public class DocumentContext
{
	private final Document document = new Document();
	private final Map<String, List<Change>> temporaryChanges = new HashMap<>();
	
	public Document getDocument()
	{
		return document;
	}
	
	public Map<String, List<Change>> getTemporaryChanges()
	{
		return temporaryChanges;
	}
}
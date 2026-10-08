package it.whodas.questionnaire.mapper;

import it.whodas.common.dto.QuestionnaireItemDto;
import it.whodas.questionnaire.domain.QuestionnaireItem;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-10-08T21:54:30+0200",
    comments = "version: 1.6.3, compiler: javac, environment: Java 24 (Oracle Corporation)"
)
@Component
public class QuestionnaireItemMapperImpl implements QuestionnaireItemMapper {

    @Override
    public QuestionnaireItemDto toDto(QuestionnaireItem entity) {
        if ( entity == null ) {
            return null;
        }

        QuestionnaireItemDto.QuestionnaireItemDtoBuilder questionnaireItemDto = QuestionnaireItemDto.builder();

        questionnaireItemDto.code( entity.getItemCode() );
        questionnaireItemDto.text( entity.getQuestionText() );
        questionnaireItemDto.domain( entity.getDomain() );
        questionnaireItemDto.domainLabel( entity.getDomainLabel() );
        questionnaireItemDto.domainLabelIt( entity.getDomainLabelIt() );
        questionnaireItemDto.questionTextIt( entity.getQuestionTextIt() );
        questionnaireItemDto.icfCode( entity.getIcfCode() );
        questionnaireItemDto.itemGroup( entity.getItemGroup() );
        questionnaireItemDto.orderNum( entity.getOrderNum() );
        questionnaireItemDto.responseType( entity.getResponseType() );

        return questionnaireItemDto.build();
    }

    @Override
    public List<QuestionnaireItemDto> toDtoList(List<QuestionnaireItem> entities) {
        if ( entities == null ) {
            return null;
        }

        List<QuestionnaireItemDto> list = new ArrayList<QuestionnaireItemDto>( entities.size() );
        for ( QuestionnaireItem questionnaireItem : entities ) {
            list.add( toDto( questionnaireItem ) );
        }

        return list;
    }

    @Override
    public QuestionnaireItem toEntity(QuestionnaireItemDto dto) {
        if ( dto == null ) {
            return null;
        }

        QuestionnaireItem.QuestionnaireItemBuilder questionnaireItem = QuestionnaireItem.builder();

        questionnaireItem.itemCode( dto.getCode() );
        questionnaireItem.questionText( dto.getText() );
        questionnaireItem.domain( dto.getDomain() );
        questionnaireItem.domainLabel( dto.getDomainLabel() );
        questionnaireItem.domainLabelIt( dto.getDomainLabelIt() );
        questionnaireItem.questionTextIt( dto.getQuestionTextIt() );
        questionnaireItem.icfCode( dto.getIcfCode() );
        questionnaireItem.itemGroup( dto.getItemGroup() );
        questionnaireItem.orderNum( dto.getOrderNum() );
        questionnaireItem.responseType( dto.getResponseType() );

        return questionnaireItem.build();
    }

    @Override
    public void update(QuestionnaireItemDto dto, QuestionnaireItem entity) {
        if ( dto == null ) {
            return;
        }

        if ( dto.getText() != null ) {
            entity.setQuestionText( dto.getText() );
        }
        if ( dto.getDomain() != null ) {
            entity.setDomain( dto.getDomain() );
        }
        if ( dto.getDomainLabel() != null ) {
            entity.setDomainLabel( dto.getDomainLabel() );
        }
        if ( dto.getDomainLabelIt() != null ) {
            entity.setDomainLabelIt( dto.getDomainLabelIt() );
        }
        if ( dto.getQuestionTextIt() != null ) {
            entity.setQuestionTextIt( dto.getQuestionTextIt() );
        }
        if ( dto.getIcfCode() != null ) {
            entity.setIcfCode( dto.getIcfCode() );
        }
        if ( dto.getItemGroup() != null ) {
            entity.setItemGroup( dto.getItemGroup() );
        }
        if ( dto.getOrderNum() != null ) {
            entity.setOrderNum( dto.getOrderNum() );
        }
        if ( dto.getResponseType() != null ) {
            entity.setResponseType( dto.getResponseType() );
        }
    }
}
